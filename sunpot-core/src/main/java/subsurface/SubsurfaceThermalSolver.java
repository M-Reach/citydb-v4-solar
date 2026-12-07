package subsurface;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Validated 1D vertical subsurface heat-transfer solver extending {@code sunpot-core}.
 *
 * <p>Implements three coupled/standalone formulations matching Stage 3 of the thesis pipeline:
 * <ol>
 *   <li>Linearized Surface Energy Balance (SEB) forced by {@code sunpot-core} Sky View Factor (SVF)
 *       and hourly meteorology.</li>
 *   <li>Exact piecewise-constant discrete Duhamel convolution (semi-infinite homogeneous medium,
 *       Carslaw &amp; Jaeger) accelerated with an in-place radix-2 Cooley-Tukey FFT.</li>
 *   <li>Unconditionally stable 1D Crank-Nicolson finite-difference PDE solver
 *       ({@code dT/dt = alpha * d^2T/dz^2}) using a pre-factored Thomas tridiagonal solver with
 *       Dirichlet upper BC and zero-flux Neumann lower BC.</li>
 * </ol>
 */
public final class SubsurfaceThermalSolver {

    private SubsurfaceThermalSolver() {
    }

    /**
     * Computes linearized Surface Energy Balance skin temperature {@code T_surf(t)}:
     * <pre>
     *   h_conv(t) = h0 + hw * max(v_w(t), 0)
     *   T_surf(t) = T_air(t) + dt0 + (eta * G(t) * SVF) / h_conv(t)
     * </pre>
     */
    public static double[] computeSurfaceTemperature(
            MeteorologicalForcing forcing,
            SubsurfaceCoverProfile profile,
            double svf) {
        if (!Double.isFinite(svf) || svf < 0.0 || svf > 1.0) {
            throw new IllegalArgumentException("SVF must be finite and in [0, 1], got: " + svf);
        }
        int n = forcing.length();
        double[] tSurf = new double[n];
        double eta = profile.getEtaEff();
        double h0 = profile.getH0Wm2K();
        double hw = profile.getHwWm2KPerMs();
        double dt0 = profile.getDt0OffsetC();

        for (int t = 0; t < n; t++) {
            double wind = Math.max(forcing.getWindSpeedMs(t), 0.0);
            double hConv = h0 + hw * wind;
            tSurf[t] = forcing.getAirTempC(t) + dt0 + (eta * forcing.getGlobalRadWm2(t) * svf) / hConv;
        }
        return tSurf;
    }

    /**
     * Exact piecewise-constant step-response Duhamel weights {@code w(z, k)} for {@code k = 1..K}:
     * <pre>
     *   w(z, k) = erfc(z / (2 * sqrt(alpha * k * dt))) - erfc(z / (2 * sqrt(alpha * (k-1) * dt)))
     * </pre>
     */
    public static double[] duhamelWeights(
            double depthM,
            double alphaM2s,
            int memorySteps,
            double dtSeconds) {
        if (depthM <= 0.0 || alphaM2s <= 0.0 || memorySteps <= 0 || dtSeconds <= 0.0) {
            throw new IllegalArgumentException("depthM, alphaM2s, memorySteps, and dtSeconds must be > 0");
        }
        double[] w = new double[memorySteps];
        double prevErfc = 0.0; // erfc(+Infinity) = 0
        for (int k = 1; k <= memorySteps; k++) {
            double u = depthM / (2.0 * Math.sqrt(alphaM2s * k * dtSeconds));
            double currErfc = ErrorFunction.erfc(u);
            w[k - 1] = currErfc - prevErfc;
            prevErfc = currErfc;
        }
        return w;
    }

    /**
     * Strictly causal discrete Duhamel convolution:
     * <pre>
     *   T(z, t) = T_deep * (1 - sum(w)) + sum_{k=1}^{K} T_surf(t - k*dt) * w(z, k)
     * </pre>
     * Left boundary is padded with {@code tDeepC} so indices {@code t >= K} are exact causal.
     */
    public static double[] solveDuhamelExact(
            double[] tSurf,
            double depthM,
            double alphaM2s,
            int memorySteps,
            double tDeepC,
            double dtSeconds) {
        double[] w = duhamelWeights(depthM, alphaM2s, memorySteps, dtSeconds);
        return solveDuhamelWithWeights(tSurf, w, tDeepC);
    }

    /**
     * Executes causal discrete Duhamel convolution using precomputed weights {@code w}
     * (reusable across all ground points sharing the same depth and thermal diffusivity).
     */
    public static double[] solveDuhamelWithWeights(
            double[] tSurf,
            double[] weights,
            double tDeepC) {
        int n = tSurf.length;
        int kLen = weights.length;
        double wSum = 0.0;
        for (double v : weights) {
            wSum += v;
        }
        double deepTerm = tDeepC * (1.0 - wSum);

        // Build shifted padded signal: length = K + N - 1, where idx = 0..K-1 is tDeepC
        // and idx = K..K+N-2 is tSurf[0..N-2], so valid convolution output[t] uses tSurf[t-1..t-K].
        int sigLen = kLen + n - 1;
        double[] padded = new double[sigLen];
        Arrays.fill(padded, 0, kLen, tDeepC);
        if (n > 1) {
            System.arraycopy(tSurf, 0, padded, kLen, n - 1);
        }

        double[] conv = convolveValid(padded, weights);
        double[] out = new double[n];
        for (int t = 0; t < n; t++) {
            out[t] = deepTerm + conv[t];
        }
        return out;
    }

    /**
     * Unconditionally stable 1D Crank-Nicolson finite-difference heat conduction solver:
     * {@code dT/dt = alpha * d^2T/dz^2}.
     *
     * <p>Upper Dirichlet BC at {@code zTopM}, lower zero-flux Neumann BC at {@code zBotM},
     * with pre-factored Thomas tridiagonal elimination and {@code spinupSteps} prepended from
     * the start of {@code upperBc}.
     *
     * @return ordered map from each requested target depth (m) to its hourly temperature series
     */
    public static Map<Double, double[]> solveCrankNicolson1D(
            double[] upperBc,
            double alphaM2s,
            double dtSeconds,
            double zTopM,
            double zBotM,
            double dzM,
            double[] targetDepthsM,
            int spinupSteps) {
        if (upperBc == null || upperBc.length == 0) {
            throw new IllegalArgumentException("upperBc must be non-empty");
        }
        if (alphaM2s <= 0.0 || dtSeconds <= 0.0 || dzM <= 0.0 || zBotM <= zTopM + dzM) {
            throw new IllegalArgumentException("Invalid physical or grid parameters");
        }

        int nNodes = (int) Math.floor((zBotM - zTopM + 1e-9) / dzM) + 1;
        int m = nNodes - 1; // unknowns: indices 1..nNodes-1 (index 0 is Dirichlet BC)

        int nSteps = upperBc.length;
        int nSpin = Math.max(0, Math.min(spinupSteps, nSteps));
        int nTotal = nSpin + nSteps;

        double[] fullBc = new double[nTotal];
        if (nSpin > 0) {
            System.arraycopy(upperBc, 0, fullBc, 0, nSpin);
        }
        System.arraycopy(upperBc, 0, fullBc, nSpin, nSteps);

        // Initial uniform temperature = mean of spin-up window (or full series if no spin-up)
        double meanInit = 0.0;
        int initCount = (nSpin > 0) ? nSpin : nSteps;
        for (int i = 0; i < initCount; i++) {
            meanInit += fullBc[i];
        }
        meanInit /= initCount;

        double r = alphaM2s * dtSeconds / (dzM * dzM);
        double halfR = 0.5 * r;
        double oneMinusR = 1.0 - r;

        // Pre-factor constant tridiagonal system (Thomas algorithm)
        double[] lower = new double[m - 1];
        Arrays.fill(lower, -halfR);
        lower[m - 2] = -r; // zero-flux reflection at bottom node

        double[] cPrime = new double[m - 1];
        double[] invDenom = new double[m];
        double diag = 1.0 + r;
        double upper = -halfR;

        invDenom[0] = 1.0 / diag;
        cPrime[0] = upper * invDenom[0];
        for (int i = 1; i < m - 1; i++) {
            double denom = diag - lower[i - 1] * cPrime[i - 1];
            invDenom[i] = 1.0 / denom;
            cPrime[i] = upper * invDenom[i];
        }
        invDenom[m - 1] = 1.0 / (diag - lower[m - 2] * cPrime[m - 2]);

        // Map target depths to reduced unknown indices
        int[] targetIdx = new int[targetDepthsM.length];
        Map<Double, double[]> outputs = new LinkedHashMap<>();
        double[][] outArrays = new double[targetDepthsM.length][nSteps];
        for (int d = 0; d < targetDepthsM.length; d++) {
            int idx = (int) Math.round((targetDepthsM[d] - zTopM) / dzM) - 1;
            if (idx < 0 || idx >= m) {
                throw new IllegalArgumentException(
                        "Target depth " + targetDepthsM[d] + " m is outside interior grid (" + zTopM + ", " + zBotM + "]");
            }
            targetIdx[d] = idx;
            outputs.put(targetDepthsM[d], outArrays[d]);
        }

        double[] u = new double[m];
        Arrays.fill(u, meanInit);
        double[] rhs = new double[m];
        double[] dPrime = new double[m];

        for (int t = 0; t < nTotal; t++) {
            double bcPrev = (t > 0) ? fullBc[t - 1] : fullBc[0];
            double bcCurr = fullBc[t];

            rhs[0] = halfR * (bcPrev + bcCurr) + oneMinusR * u[0] + halfR * u[1];
            for (int i = 1; i < m - 1; i++) {
                rhs[i] = halfR * u[i - 1] + oneMinusR * u[i] + halfR * u[i + 1];
            }
            rhs[m - 1] = r * u[m - 2] + oneMinusR * u[m - 1];

            // Forward sweep
            dPrime[0] = rhs[0] * invDenom[0];
            for (int i = 1; i < m; i++) {
                dPrime[i] = (rhs[i] - lower[i - 1] * dPrime[i - 1]) * invDenom[i];
            }
            // Back substitution
            u[m - 1] = dPrime[m - 1];
            for (int i = m - 2; i >= 0; i--) {
                u[i] = dPrime[i] - cPrime[i] * u[i + 1];
            }

            if (t >= nSpin) {
                int outIdx = t - nSpin;
                for (int d = 0; d < targetIdx.length; d++) {
                    outArrays[d][outIdx] = u[targetIdx[d]];
                }
            }
        }

        return outputs;
    }

    /**
     * Computes valid linear convolution {@code out[i] = sum_{m=0}^{K-1} signal[i + K - 1 - m] * kernel[m]}
     * matching {@code scipy.signal.fftconvolve(signal, kernel, mode='valid')}.
     * Uses direct summation for small kernels and radix-2 Cooley-Tukey FFT for large kernels.
     */
    private static double[] convolveValid(double[] signal, double[] kernel) {
        int sLen = signal.length;
        int kLen = kernel.length;
        int outLen = sLen - kLen + 1;
        if (outLen <= 0) {
            throw new IllegalArgumentException("Signal length must be >= kernel length");
        }

        // Direct O(outLen * kLen) for small problems; FFT O(N log N) for larger series
        if ((long) outLen * kLen <= 200_000L) {
            double[] out = new double[outLen];
            for (int i = 0; i < outLen; i++) {
                double sum = 0.0;
                int base = i + kLen - 1;
                for (int m = 0; m < kLen; m++) {
                    sum += signal[base - m] * kernel[m];
                }
                out[i] = sum;
            }
            return out;
        }

        int fullLen = sLen + kLen - 1;
        int fftLen = 1;
        while (fftLen < fullLen) {
            fftLen <<= 1;
        }

        double[] sRe = new double[fftLen];
        double[] sIm = new double[fftLen];
        double[] kRe = new double[fftLen];
        double[] kIm = new double[fftLen];
        System.arraycopy(signal, 0, sRe, 0, sLen);
        System.arraycopy(kernel, 0, kRe, 0, kLen);

        fft(sRe, sIm, false);
        fft(kRe, kIm, false);

        for (int i = 0; i < fftLen; i++) {
            double re = sRe[i] * kRe[i] - sIm[i] * kIm[i];
            double im = sRe[i] * kIm[i] + sIm[i] * kRe[i];
            sRe[i] = re;
            sIm[i] = im;
        }

        fft(sRe, sIm, true);

        double[] out = new double[outLen];
        System.arraycopy(sRe, kLen - 1, out, 0, outLen);
        return out;
    }

    /**
     * In-place iterative radix-2 Cooley-Tukey FFT.
     */
    private static void fft(double[] re, double[] im, boolean inverse) {
        int n = re.length;
        for (int i = 1, j = 0; i < n; i++) {
            int bit = n >> 1;
            for (; (j & bit) != 0; bit >>= 1) {
                j ^= bit;
            }
            j ^= bit;
            if (i < j) {
                double tmpR = re[i];
                re[i] = re[j];
                re[j] = tmpR;
                double tmpI = im[i];
                im[i] = im[j];
                im[j] = tmpI;
            }
        }

        for (int len = 2; len <= n; len <<= 1) {
            double ang = 2.0 * Math.PI / len * (inverse ? 1.0 : -1.0);
            double wLenRe = Math.cos(ang);
            double wLenIm = Math.sin(ang);
            int half = len >> 1;
            for (int i = 0; i < n; i += len) {
                double wRe = 1.0;
                double wIm = 0.0;
                for (int j = 0; j < half; j++) {
                    int uIdx = i + j;
                    int vIdx = i + j + half;
                    double uRe = re[uIdx];
                    double uIm = im[uIdx];
                    double vRe = re[vIdx] * wRe - im[vIdx] * wIm;
                    double vIm = re[vIdx] * wIm + im[vIdx] * wRe;
                    re[uIdx] = uRe + vRe;
                    im[uIdx] = uIm + vIm;
                    re[vIdx] = uRe - vRe;
                    im[vIdx] = uIm - vIm;
                    double nextWRe = wRe * wLenRe - wIm * wLenIm;
                    wIm = wRe * wLenIm + wIm * wLenRe;
                    wRe = nextWRe;
                }
            }
        }

        if (inverse) {
            for (int i = 0; i < n; i++) {
                re[i] /= n;
                im[i] /= n;
            }
        }
    }
}
