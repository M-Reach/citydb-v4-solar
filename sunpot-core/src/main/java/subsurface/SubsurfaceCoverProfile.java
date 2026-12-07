package subsurface;

/**
 * Immutable thermal and linearized Surface Energy Balance (SEB) parameter profile
 * for an urban ground cover class.
 *
 * <p>Factory presets correspond to the cover-pooled Zürich-Höngg calibration
 * (2024–2025 training, strictly out-of-year 2026 validated) from Stage 3 of the
 * subsurface soil-temperature pipeline:
 * <ul>
 *   <li>Linearized SEB: {@code T_surf(t) = T_air(t) + dt0 + (eta * G(t) * SVF) / (h0 + hw * max(v_w(t), 0))}</li>
 *   <li>1D heat conduction: {@code dT/dt = alpha * d^2T/dz^2}</li>
 * </ul>
 */
public final class SubsurfaceCoverProfile {

    private final String coverName;
    private final double etaEff;
    private final double h0Wm2K;
    private final double hwWm2KPerMs;
    private final double dt0OffsetC;
    private final double alphaDuhamelM2s;
    private final double alphaCrankNicolsonM2s;
    private final double tDeepC;

    public SubsurfaceCoverProfile(
            String coverName,
            double etaEff,
            double h0Wm2K,
            double hwWm2KPerMs,
            double dt0OffsetC,
            double alphaDuhamelM2s,
            double alphaCrankNicolsonM2s,
            double tDeepC) {
        if (coverName == null || coverName.trim().isEmpty()) {
            throw new IllegalArgumentException("coverName must not be blank");
        }
        if (h0Wm2K <= 0.0 || hwWm2KPerMs < 0.0) {
            throw new IllegalArgumentException("Convective coefficients must satisfy h0 > 0 and hw >= 0");
        }
        if (alphaDuhamelM2s <= 0.0 || alphaCrankNicolsonM2s <= 0.0) {
            throw new IllegalArgumentException("Thermal diffusivity alpha must be strictly positive");
        }
        this.coverName = coverName;
        this.etaEff = etaEff;
        this.h0Wm2K = h0Wm2K;
        this.hwWm2KPerMs = hwWm2KPerMs;
        this.dt0OffsetC = dt0OffsetC;
        this.alphaDuhamelM2s = alphaDuhamelM2s;
        this.alphaCrankNicolsonM2s = alphaCrankNicolsonM2s;
        this.tDeepC = tDeepC;
    }

    /**
     * Calibrated Zürich-Höngg Asphalt cover profile (Stage 3 SEB + Duhamel / 1D Crank-Nicolson).
     */
    public static SubsurfaceCoverProfile asphaltZurichHoengg() {
        return new SubsurfaceCoverProfile(
                "Asphalt",
                0.933,
                16.42,
                3.8,
                0.364,
                6.932e-7,
                7.169472096316926e-7,
                8.0);
    }

    /**
     * Calibrated Zürich-Höngg Meadow cover profile (Stage 3 SEB + Duhamel / 1D Crank-Nicolson).
     */
    public static SubsurfaceCoverProfile meadowZurichHoengg() {
        return new SubsurfaceCoverProfile(
                "Meadow",
                0.150,
                15.96,
                3.8,
                2.547,
                9.102e-7,
                1.0604536685550454e-6,
                14.22);
    }

    public String getCoverName() {
        return coverName;
    }

    public double getEtaEff() {
        return etaEff;
    }

    public double getH0Wm2K() {
        return h0Wm2K;
    }

    public double getHwWm2KPerMs() {
        return hwWm2KPerMs;
    }

    public double getDt0OffsetC() {
        return dt0OffsetC;
    }

    public double getAlphaDuhamelM2s() {
        return alphaDuhamelM2s;
    }

    public double getAlphaCrankNicolsonM2s() {
        return alphaCrankNicolsonM2s;
    }

    public double getTDeepC() {
        return tDeepC;
    }
}
