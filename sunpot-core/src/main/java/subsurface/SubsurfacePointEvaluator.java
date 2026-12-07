package subsurface;

import result.SunPotPointResultSet;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tile-scalable evaluator that bridges {@code sunpot-core}'s native {@link SunPotPointResultSet}
 * (specifically its computed Sky View Factor) into {@link SubsurfaceThermalSolver}.
 *
 * <p><strong>Linearity Optimization for City-Scale Runs:</strong>
 * Because the linearized SEB upper boundary condition is affine in SVF
 * ({@code T_surf(t; SVF) = T_base(t) + SVF * dT_sol(t)}) and Duhamel convolution is linear,
 * this evaluator precomputes the convolved base response {@code T_base_conv(z, t)} and unit-SVF
 * solar gain {@code dT_sol_conv(z, t)} once per cover profile and depth. Each ground point is then
 * evaluated in {@code O(N)} multiply-adds without repeating FFTs, enabling millions of corridor
 * points to be processed with minimal JVM heap overhead.
 */
public final class SubsurfacePointEvaluator {

    private final SubsurfaceCoverProfile profile;
    private final double[] targetDepthsM;
    private final int evalStartIndex;
    private final int evalLength;
    private final Map<Double, double[]> baseConvolvedByDepth;
    private final Map<Double, double[]> solarGainConvolvedByDepth;

    /**
     * Constructs a pre-convolved evaluator for a fixed cover profile, meteorological forcing,
     * Duhamel memory length {@code memorySteps}, and evaluation window {@code [evalStartIndex, N)}.
     */
    public SubsurfacePointEvaluator(
            MeteorologicalForcing forcing,
            SubsurfaceCoverProfile profile,
            double[] targetDepthsM,
            int memorySteps,
            int evalStartIndex) {
        if (forcing == null || profile == null || targetDepthsM == null || targetDepthsM.length == 0) {
            throw new IllegalArgumentException("forcing, profile, and targetDepthsM must be non-null/non-empty");
        }
        if (evalStartIndex < 0 || evalStartIndex >= forcing.length()) {
            throw new IllegalArgumentException("evalStartIndex out of range: " + evalStartIndex);
        }

        this.profile = profile;
        this.targetDepthsM = targetDepthsM.clone();
        this.evalStartIndex = evalStartIndex;
        this.evalLength = forcing.length() - evalStartIndex;

        // Precompute SVF=0 base surface forcing and SVF=1 unit-solar surface forcing
        double[] tSurfBase = SubsurfaceThermalSolver.computeSurfaceTemperature(forcing, profile, 0.0);
        double[] tSurfFull = SubsurfaceThermalSolver.computeSurfaceTemperature(forcing, profile, 1.0);
        double[] dTSol = new double[forcing.length()];
        for (int t = 0; t < forcing.length(); t++) {
            dTSol[t] = tSurfFull[t] - tSurfBase[t];
        }

        this.baseConvolvedByDepth = new LinkedHashMap<>();
        this.solarGainConvolvedByDepth = new LinkedHashMap<>();

        for (double z : this.targetDepthsM) {
            double[] w = SubsurfaceThermalSolver.duhamelWeights(
                    z, profile.getAlphaDuhamelM2s(), memorySteps, forcing.getDtSeconds());
            double[] baseConv = SubsurfaceThermalSolver.solveDuhamelWithWeights(tSurfBase, w, profile.getTDeepC());
            double[] solConv = SubsurfaceThermalSolver.solveDuhamelWithWeights(dTSol, w, 0.0);
            baseConvolvedByDepth.put(z, baseConv);
            solarGainConvolvedByDepth.put(z, solConv);
        }
    }

    /**
     * Reconstructs the full hourly subsurface temperature time series at depth {@code depthM}
     * for a {@link SunPotPointResultSet}.
     */
    public double[] evaluateSeries(SunPotPointResultSet pointResult, double depthM) {
        double svf = extractValidSvf(pointResult);
        return evaluateSeriesForSvf(svf, depthM);
    }

    /**
     * Reconstructs the full hourly subsurface temperature time series at depth {@code depthM}
     * for an explicit SVF in {@code [0, 1]}.
     */
    public double[] evaluateSeriesForSvf(double svf, double depthM) {
        double[] base = baseConvolvedByDepth.get(depthM);
        double[] sol = solarGainConvolvedByDepth.get(depthM);
        if (base == null || sol == null) {
            throw new IllegalArgumentException("Depth " + depthM + " m was not precomputed in this evaluator");
        }
        double[] out = new double[base.length];
        for (int t = 0; t < base.length; t++) {
            out[t] = base[t] + svf * sol[t];
        }
        return out;
    }

    /**
     * Evaluates summary subsurface thermal statistics across all configured depths for a
     * {@code sunpot-core} {@link SunPotPointResultSet} over {@code [evalStartIndex, N)}.
     */
    public SubsurfacePointResult evaluateSummary(SunPotPointResultSet pointResult) {
        double svf = extractValidSvf(pointResult);
        Map<Double, SubsurfacePointResult.DepthSummary> summaries = new LinkedHashMap<>();
        double[] scratch = new double[evalLength];

        for (double z : targetDepthsM) {
            double[] base = baseConvolvedByDepth.get(z);
            double[] sol = solarGainConvolvedByDepth.get(z);

            double sum = 0.0;
            double min = Double.POSITIVE_INFINITY;
            double max = Double.NEGATIVE_INFINITY;
            for (int i = 0; i < evalLength; i++) {
                double val = base[evalStartIndex + i] + svf * sol[evalStartIndex + i];
                scratch[i] = val;
                sum += val;
                if (val < min) {
                    min = val;
                }
                if (val > max) {
                    max = val;
                }
            }
            double finalTemp = scratch[evalLength - 1];
            Arrays.sort(scratch);
            int p95Idx = Math.min(evalLength - 1, (int) Math.floor(0.95 * (evalLength - 1)));
            double p95 = scratch[p95Idx];

            summaries.put(z, new SubsurfacePointResult.DepthSummary(
                    z, sum / evalLength, min, max, p95, finalTemp));
        }

        return new SubsurfacePointResult(svf, profile.getCoverName(), summaries);
    }

    private static double extractValidSvf(SunPotPointResultSet pointResult) {
        if (pointResult == null) {
            throw new IllegalArgumentException("pointResult must not be null");
        }
        double svf = pointResult.getSkyViewFactor();
        if (!Double.isFinite(svf) || svf < 0.0 || svf > 1.0) {
            throw new IllegalArgumentException("PointResultSet has invalid/unset SVF: " + svf);
        }
        return svf;
    }
}
