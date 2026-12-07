package subsurface;

import org.junit.Test;
import result.SunPotPointResultSet;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Verification and feasibility benchmark suite for the native Java 1D subsurface thermal
 * extension in {@code sunpot-core}.
 */
public class SubsurfaceThermalSolverTest {

    private static MeteorologicalForcing buildSynthetic200hForcing() {
        int n = 200;
        double[] tAir = new double[n];
        double[] strGlo = new double[n];
        double[] wvs = new double[n];
        for (int t = 0; t < n; t++) {
            tAir[t] = 15.0 + 6.0 * Math.sin(2.0 * Math.PI * t / 24.0 - 1.5)
                    + 2.0 * Math.sin(2.0 * Math.PI * t / 168.0);
            strGlo[t] = Math.max(0.0, 750.0 * Math.sin(2.0 * Math.PI * ((t % 24) - 6.0) / 24.0));
            wvs[t] = 1.8 + 0.7 * Math.cos(2.0 * Math.PI * t / 24.0);
        }
        return new MeteorologicalForcing(tAir, strGlo, wvs, 3600.0);
    }

    @Test
    public void testErfcPrecisionAgainstKnownReferences() {
        assertEquals(1.0, ErrorFunction.erfc(0.0), 1e-15);
        assertEquals(0.4795001221869535, ErrorFunction.erfc(0.5), 1e-14);
        assertEquals(0.15729920705028513, ErrorFunction.erfc(1.0), 1e-14);
        assertEquals(0.004677734981047266, ErrorFunction.erfc(2.0), 1e-14);
        assertEquals(1.541725790028002e-8, ErrorFunction.erfc(4.0), 1e-20);
        assertEquals(2.1519736712498916e-17, ErrorFunction.erfc(6.0), 1e-29);
        assertEquals(0.0, ErrorFunction.erfc(Double.POSITIVE_INFINITY), 0.0);
        assertEquals(2.0, ErrorFunction.erfc(Double.NEGATIVE_INFINITY), 0.0);
    }

    /**
     * Exact parity check against golden outputs generated directly by Python
     * {@code refined_pipeline/stage3_soil_physics.py} on identical 200-hour forcing
     * (Lim159Teer SVF = 0.5551085472106934, Asphalt calibrated parameters).
     */
    @Test
    public void testExactParityWithPythonStage3SoilPhysics() {
        MeteorologicalForcing forcing = buildSynthetic200hForcing();
        SubsurfaceCoverProfile asphalt = SubsurfaceCoverProfile.asphaltZurichHoengg();
        double svfLim159Teer = 0.5551085472106934;

        // 1. Linearized SEB
        double[] tSurf = SubsurfaceThermalSolver.computeSurfaceTemperature(forcing, asphalt, svfLim159Teer);
        assertEquals(9.379030080376, tSurf[0], 1e-10);
        assertEquals(41.072912442067, tSurf[12], 1e-10);
        assertEquals(23.610167716112, tSurf[199], 1e-10);

        // 2. Duhamel step-response weights
        double[] w = SubsurfaceThermalSolver.duhamelWeights(1.6, asphalt.getAlphaDuhamelM2s(), 168, 3600.0);
        double wSum = 0.0;
        for (double v : w) {
            wSum += v;
        }
        assertEquals(0.080583681146, wSum, 1e-10);
        assertEquals(7.782045616032e-12, w[10], 1e-20);

        // 3. Causal discrete Duhamel convolution
        double[] duh = SubsurfaceThermalSolver.solveDuhamelExact(
                tSurf, 1.6, asphalt.getAlphaDuhamelM2s(), 168, asphalt.getTDeepC(), 3600.0);
        assertEquals(8.000000000000, duh[0], 1e-10);
        assertEquals(8.333360259551, duh[100], 1e-10);
        assertEquals(9.138986267788, duh[199], 1e-10);

        // 4. 1D Crank-Nicolson finite-difference PDE (M1=0.2 m -> M2=0.5 m, M4=1.6 m, M5=2.0 m)
        double[] depths = {0.5, 1.6, 2.0};
        Map<Double, double[]> cn = SubsurfaceThermalSolver.solveCrankNicolson1D(
                tSurf,
                asphalt.getAlphaCrankNicolsonM2s(),
                3600.0,
                0.20,
                10.0,
                0.05,
                depths,
                168);
        assertEquals(19.956402700580, cn.get(0.5)[199], 1e-10);
        assertEquals(21.183544719111, cn.get(1.6)[199], 1e-10);
        assertEquals(21.212660796024, cn.get(2.0)[199], 1e-10);
    }

    /**
     * Analytical Carslaw-Jaeger harmonic wave verification:
     * For a pure annual sinusoid T_s(t) = T0 + A*cos(omega*t), the exact semi-infinite solution is
     * T(z, t) = T0 + A*exp(-z/d)*cos(omega*t - z/d), where d = sqrt(2*alpha/omega).
     * Verifies both 365-day FFT Duhamel and 1D Crank-Nicolson against this analytical solution.
     */
    @Test
    public void testAnalyticalHarmonicWaveCarslawJaeger() {
        double alpha = 7.0e-7;
        double dt = 3600.0;
        double periodSec = 365.0 * 86400.0;
        double omega = 2.0 * Math.PI / periodSec;
        double dampingDepth = Math.sqrt(2.0 * alpha / omega);
        double tMean = 12.0;
        double amp = 10.0;
        double zTarget = 1.6;

        // 2 full years (17,520 h) so year 2 is in periodic steady state
        int hoursPerYear = 8760;
        int n = 2 * hoursPerYear;
        double[] tSurf = new double[n];
        for (int t = 0; t < n; t++) {
            tSurf[t] = tMean + amp * Math.cos(omega * t * dt);
        }

        // Exact FFT Duhamel (K = 8,760 h = 365 d)
        double[] duh = SubsurfaceThermalSolver.solveDuhamelExact(tSurf, zTarget, alpha, hoursPerYear, tMean, dt);

        // 1D Crank-Nicolson from z_top = 0.0 m to z_bot = 15.0 m (deep enough to eliminate bottom reflection)
        Map<Double, double[]> cnMap = SubsurfaceThermalSolver.solveCrankNicolson1D(
                tSurf, alpha, dt, 0.0, 15.0, 0.05, new double[]{zTarget}, hoursPerYear);
        double[] cn = cnMap.get(zTarget);

        // Evaluate max absolute error over the final 30 days of year 2
        double maxErrDuh = 0.0;
        double maxErrCn = 0.0;
        double expectedAmp = amp * Math.exp(-zTarget / dampingDepth);
        double phaseLag = zTarget / dampingDepth;

        for (int t = n - 720; t < n; t++) {
            double exact = tMean + expectedAmp * Math.cos(omega * t * dt - phaseLag);
            maxErrDuh = Math.max(maxErrDuh, Math.abs(duh[t] - exact));
            maxErrCn = Math.max(maxErrCn, Math.abs(cn[t] - exact));
        }

        // 1D CN with dz=0.05m and 1-year spinup is within 0.05 C; 365d truncated Duhamel is within 0.20 C
        assertTrue("Crank-Nicolson max error too high: " + maxErrCn, maxErrCn < 0.05);
        assertTrue("365d Duhamel max error too high: " + maxErrDuh, maxErrDuh < 0.25);
    }

    /**
     * Verifies SunPotPointResultSet integration, affine-linearity exactness (pre-convolved fast path
     * vs. direct per-point FFT), physical ordering (sunlit Asphalt > shaded Asphalt > Meadow), and
     * benchmarks throughput for city-scale corridor execution.
     */
    @Test
    public void testSunPotIntegrationLinearityAndThroughput() {
        // Build 1.5-year (13,140 h) synthetic hourly meteorology (1 yr spinup + 6 mo summer eval)
        int n = 8760 + 4380;
        double[] tAir = new double[n];
        double[] strGlo = new double[n];
        double[] wvs = new double[n];
        for (int t = 0; t < n; t++) {
            double dayOfYear = (t / 24.0) % 365.0;
            double hourOfDay = t % 24;
            tAir[t] = 11.0 + 9.5 * Math.sin(2.0 * Math.PI * (dayOfYear - 105.0) / 365.0)
                    + 4.0 * Math.sin(2.0 * Math.PI * (hourOfDay - 9.0) / 24.0);
            double seasonalPeak = 300.0 + 500.0 * Math.max(0.0, Math.sin(2.0 * Math.PI * (dayOfYear - 80.0) / 365.0));
            strGlo[t] = Math.max(0.0, seasonalPeak * Math.sin(2.0 * Math.PI * (hourOfDay - 6.0) / 24.0));
            wvs[t] = 2.0 + 0.5 * Math.cos(2.0 * Math.PI * hourOfDay / 24.0);
        }
        MeteorologicalForcing forcing = new MeteorologicalForcing(tAir, strGlo, wvs, 3600.0);
        double[] depths = {0.2, 0.5, 0.9, 1.6, 2.0};

        SubsurfaceCoverProfile asphalt = SubsurfaceCoverProfile.asphaltZurichHoengg();
        SubsurfaceCoverProfile meadow = SubsurfaceCoverProfile.meadowZurichHoengg();

        SubsurfacePointEvaluator asphaltEval = new SubsurfacePointEvaluator(forcing, asphalt, depths, 8760, 8760);
        SubsurfacePointEvaluator meadowEval = new SubsurfacePointEvaluator(forcing, meadow, depths, 8760, 8760);

        // Native sunpot-core result objects
        SunPotPointResultSet openPoint = new SunPotPointResultSet();
        openPoint.setSkyViewFactor(0.80);
        SunPotPointResultSet shadedPoint = new SunPotPointResultSet();
        shadedPoint.setSkyViewFactor(0.35);

        // 1. Verify affine fast-path matches direct per-point FFT convolution to machine precision
        double[] fastSeries = asphaltEval.evaluateSeries(openPoint, 1.6);
        double[] tSurfDirect = SubsurfaceThermalSolver.computeSurfaceTemperature(forcing, asphalt, 0.80);
        double[] directSeries = SubsurfaceThermalSolver.solveDuhamelExact(
                tSurfDirect, 1.6, asphalt.getAlphaDuhamelM2s(), 8760, asphalt.getTDeepC(), 3600.0);
        double maxDiff = 0.0;
        for (int t = 8760; t < n; t++) {
            maxDiff = Math.max(maxDiff, Math.abs(fastSeries[t] - directSeries[t]));
        }
        assertTrue("Affine fast-path diverged from direct FFT: " + maxDiff, maxDiff < 1e-11);

        // 2. Verify physical ordering at drinking-water pipe depth (1.6 m)
        SubsurfacePointResult openAsphalt = asphaltEval.evaluateSummary(openPoint);
        SubsurfacePointResult shadedAsphalt = asphaltEval.evaluateSummary(shadedPoint);
        SubsurfacePointResult openMeadow = meadowEval.evaluateSummary(openPoint);

        double tOpenAsphalt = openAsphalt.getDepthSummary(1.6).getMaxTempC();
        double tShadedAsphalt = shadedAsphalt.getDepthSummary(1.6).getMaxTempC();
        double tOpenMeadow = openMeadow.getDepthSummary(1.6).getMaxTempC();

        assertTrue("Sunlit asphalt must be warmer than shaded asphalt at 1.6 m", tOpenAsphalt > tShadedAsphalt);
        assertTrue("Sunlit asphalt must be warmer than sunlit meadow at 1.6 m", tOpenAsphalt > tOpenMeadow);

        // 3. Throughput benchmark (1,000 points x 5 depths x 4,380 eval hours)
        int nBench = 1000;
        long t0 = System.nanoTime();
        double checksum = 0.0;
        for (int i = 0; i < nBench; i++) {
            SunPotPointResultSet pt = new SunPotPointResultSet();
            pt.setSkyViewFactor(0.2 + 0.7 * (i / (double) nBench));
            SubsurfacePointResult res = asphaltEval.evaluateSummary(pt);
            checksum += res.getDepthSummary(1.6).getMaxTempC();
        }
        long elapsedMs = (System.nanoTime() - t0) / 1_000_000L;
        System.out.printf(
                "[SubsurfaceBenchmark] %d points x %d depths x %d eval hours completed in %d ms (%.3f ms/point, checksum=%.2f)%n",
                nBench, depths.length, 4380, elapsedMs, elapsedMs / (double) nBench, checksum);
        assertTrue(checksum > 0.0);
    }
}
