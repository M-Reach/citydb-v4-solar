package subsurface;

/**
 * Container for uniform-timestep atmospheric forcing time series driving the
 * linearized Surface Energy Balance (SEB) upper boundary condition.
 */
public final class MeteorologicalForcing {

    private final double[] airTempC;
    private final double[] globalRadWm2;
    private final double[] windSpeedMs;
    private final double dtSeconds;

    public MeteorologicalForcing(
            double[] airTempC,
            double[] globalRadWm2,
            double[] windSpeedMs,
            double dtSeconds) {
        if (airTempC == null || globalRadWm2 == null || windSpeedMs == null) {
            throw new IllegalArgumentException("Forcing arrays must not be null");
        }
        int n = airTempC.length;
        if (n == 0 || globalRadWm2.length != n || windSpeedMs.length != n) {
            throw new IllegalArgumentException("Forcing arrays must be non-empty and equal length");
        }
        if (dtSeconds <= 0.0) {
            throw new IllegalArgumentException("dtSeconds must be strictly positive");
        }
        this.airTempC = airTempC.clone();
        this.globalRadWm2 = globalRadWm2.clone();
        this.windSpeedMs = windSpeedMs.clone();
        this.dtSeconds = dtSeconds;
    }

    public int length() {
        return airTempC.length;
    }

    public double getDtSeconds() {
        return dtSeconds;
    }

    public double getAirTempC(int t) {
        return airTempC[t];
    }

    public double getGlobalRadWm2(int t) {
        return globalRadWm2[t];
    }

    public double getWindSpeedMs(int t) {
        return windSpeedMs[t];
    }
}
