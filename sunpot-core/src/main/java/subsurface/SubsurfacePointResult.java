package subsurface;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Summary subsurface thermal metrics computed for a single {@code sunpot-core} ground point
 * across one or more target burial depths (e.g., 0.2, 0.5, 0.9, 1.6, 2.0 m).
 */
public final class SubsurfacePointResult {

    public static final class DepthSummary {
        private final double depthM;
        private final double meanTempC;
        private final double minTempC;
        private final double maxTempC;
        private final double p95TempC;
        private final double finalTempC;

        public DepthSummary(
                double depthM,
                double meanTempC,
                double minTempC,
                double maxTempC,
                double p95TempC,
                double finalTempC) {
            this.depthM = depthM;
            this.meanTempC = meanTempC;
            this.minTempC = minTempC;
            this.maxTempC = maxTempC;
            this.p95TempC = p95TempC;
            this.finalTempC = finalTempC;
        }

        public double getDepthM() {
            return depthM;
        }

        public double getMeanTempC() {
            return meanTempC;
        }

        public double getMinTempC() {
            return minTempC;
        }

        public double getMaxTempC() {
            return maxTempC;
        }

        public double getP95TempC() {
            return p95TempC;
        }

        public double getFinalTempC() {
            return finalTempC;
        }
    }

    private final double skyViewFactor;
    private final String coverName;
    private final Map<Double, DepthSummary> depthSummaries;

    public SubsurfacePointResult(
            double skyViewFactor,
            String coverName,
            Map<Double, DepthSummary> depthSummaries) {
        this.skyViewFactor = skyViewFactor;
        this.coverName = coverName;
        this.depthSummaries = Collections.unmodifiableMap(new LinkedHashMap<>(depthSummaries));
    }

    public double getSkyViewFactor() {
        return skyViewFactor;
    }

    public String getCoverName() {
        return coverName;
    }

    public Map<Double, DepthSummary> getDepthSummaries() {
        return depthSummaries;
    }

    public DepthSummary getDepthSummary(double depthM) {
        return depthSummaries.get(depthM);
    }
}
