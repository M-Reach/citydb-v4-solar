package subsurface;

import result.SunPotPointResultSet;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Standalone CLI runner for the native Java 1D subsurface thermal extension in {@code sunpot-core}.
 *
 * <p>Reads an hourly meteorological CSV ({@code ts,T,StrGlo,WVs}) and a point/station CSV
 * ({@code station,cover,svf}), instantiates {@link SunPotPointResultSet} and
 * {@link SubsurfacePointEvaluator} per cover class, and writes hourly predicted subsurface
 * temperatures at {@code M1=0.2, M2=0.5, M3=0.9, M4=1.6, M5=2.0 m} to an output CSV.
 *
 * <p>Usage:
 * <pre>
 *   java -cp ... subsurface.SubsurfaceCliRunner &lt;meteo.csv&gt; &lt;stations.csv&gt; &lt;out.csv&gt; [skipHours]
 * </pre>
 */
public final class SubsurfaceCliRunner {

    private static final double[] TARGET_DEPTHS_M = {0.2, 0.5, 0.9, 1.6, 2.0};
    private static final int MEMORY_STEPS_365D = 8760;
    private static final double DT_SECONDS = 3600.0;

    private static final class StationSpec {
        final String station;
        final String cover;
        final double svf;

        StationSpec(String station, String cover, double svf) {
            this.station = station;
            this.cover = cover;
            this.svf = svf;
        }
    }

    private SubsurfaceCliRunner() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println(
                    "Usage: subsurface.SubsurfaceCliRunner <meteoCsv> <stationsCsv> <outputCsv> [skipHours]");
            System.exit(1);
        }

        Path meteoPath = Paths.get(args[0]);
        Path stationsPath = Paths.get(args[1]);
        Path outputPath = Paths.get(args[2]);
        int skipHours = (args.length >= 4) ? Integer.parseInt(args[3]) : MEMORY_STEPS_365D;

        long tStart = System.nanoTime();

        // 1. Load hourly meteorology
        List<String> timestamps = new ArrayList<>();
        List<Double> tAirList = new ArrayList<>();
        List<Double> strGloList = new ArrayList<>();
        List<Double> wvsList = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(meteoPath, StandardCharsets.UTF_8)) {
            String header = br.readLine();
            if (header == null) {
                throw new IllegalArgumentException("Empty meteorology CSV: " + meteoPath);
            }
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                timestamps.add(parts[0].trim());
                tAirList.add(Double.parseDouble(parts[1].trim()));
                strGloList.add(Double.parseDouble(parts[2].trim()));
                wvsList.add(Double.parseDouble(parts[3].trim()));
            }
        }

        int n = timestamps.size();
        double[] tAir = new double[n];
        double[] strGlo = new double[n];
        double[] wvs = new double[n];
        for (int i = 0; i < n; i++) {
            tAir[i] = tAirList.get(i);
            strGlo[i] = strGloList.get(i);
            wvs[i] = wvsList.get(i);
        }
        MeteorologicalForcing forcing = new MeteorologicalForcing(tAir, strGlo, wvs, DT_SECONDS);

        // 2. Load stations / ground points
        List<StationSpec> stations = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(stationsPath, StandardCharsets.UTF_8)) {
            String header = br.readLine();
            if (header == null) {
                throw new IllegalArgumentException("Empty stations CSV: " + stationsPath);
            }
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                stations.add(new StationSpec(
                        parts[0].trim(),
                        parts[1].trim(),
                        Double.parseDouble(parts[2].trim())));
            }
        }

        // 3. Build one pre-convolved SubsurfacePointEvaluator per cover class
        long tPreconvStart = System.nanoTime();
        Map<String, SubsurfacePointEvaluator> evaluators = new LinkedHashMap<>();
        int evalStart = Math.max(0, Math.min(skipHours, n - 1));
        for (StationSpec spec : stations) {
            evaluators.computeIfAbsent(spec.cover, cover -> {
                SubsurfaceCoverProfile profile = resolveProfile(cover);
                return new SubsurfacePointEvaluator(
                        forcing, profile, TARGET_DEPTHS_M, MEMORY_STEPS_365D, evalStart);
            });
        }
        long preconvMs = (System.nanoTime() - tPreconvStart) / 1_000_000L;

        // 4. Evaluate each station via native SunPotPointResultSet and write predictions CSV
        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }

        long tEvalStart = System.nanoTime();
        int rowsWritten = 0;
        try (BufferedWriter bw = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            bw.write("station,cover,svf,ts,M1,M2,M3,M4,M5");
            bw.newLine();

            for (StationSpec spec : stations) {
                SunPotPointResultSet pointResult = new SunPotPointResultSet();
                pointResult.setSkyViewFactor(spec.svf);

                SubsurfacePointEvaluator evaluator = evaluators.get(spec.cover);
                double[][] seriesByDepth = new double[TARGET_DEPTHS_M.length][];
                for (int d = 0; d < TARGET_DEPTHS_M.length; d++) {
                    seriesByDepth[d] = evaluator.evaluateSeries(pointResult, TARGET_DEPTHS_M[d]);
                }

                for (int t = evalStart; t < n; t++) {
                    bw.write(String.format(
                            Locale.US,
                            "%s,%s,%.6f,%s,%.6f,%.6f,%.6f,%.6f,%.6f",
                            spec.station,
                            spec.cover,
                            spec.svf,
                            timestamps.get(t),
                            seriesByDepth[0][t],
                            seriesByDepth[1][t],
                            seriesByDepth[2][t],
                            seriesByDepth[3][t],
                            seriesByDepth[4][t]));
                    bw.newLine();
                    rowsWritten++;
                }
            }
        }
        long evalAndWriteMs = (System.nanoTime() - tEvalStart) / 1_000_000L;
        long totalMs = (System.nanoTime() - tStart) / 1_000_000L;

        System.out.printf(
                Locale.US,
                "[SubsurfaceCliRunner] Completed: %d stations x %d hours (%d rows) | preconv=%d ms, eval+write=%d ms, total=%d ms%n",
                stations.size(), n - evalStart, rowsWritten, preconvMs, evalAndWriteMs, totalMs);
    }

    private static SubsurfaceCoverProfile resolveProfile(String cover) {
        if ("Asphalt".equalsIgnoreCase(cover)) {
            return SubsurfaceCoverProfile.asphaltZurichHoengg();
        }
        if ("Meadow".equalsIgnoreCase(cover)) {
            return SubsurfaceCoverProfile.meadowZurichHoengg();
        }
        throw new IllegalArgumentException("Unsupported cover class: " + cover);
    }
}
