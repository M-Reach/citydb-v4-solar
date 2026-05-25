package calibration.source;

import calibration.CalibrationData;

import java.io.BufferedReader;
import java.io.FileReader;

public class CSVData implements CalibrationData {

    private String path;
    private String delimiter = ";";

    /**
     * Initializes the CSV import for calibration parameters
     *
     * @param path file path to the CSV file (absolute or relative)
     */
    public CSVData(String path) {
        this.path = path;
    }

    /**
     * Initializes the CSV import for calibration parameters
     *
     * @param path      file path to the CSV file (absolute or relative)
     * @param delimiter String delimiter for CSV columns
     */
    public CSVData(String path, String delimiter) {
        this.path = path;
        this.delimiter = delimiter;
    }

    @Override
    public double[][] readParameters() {
        double[][] para = new double[12][7];
        try {
            FileReader fileReader = new FileReader(path);
            BufferedReader br = new BufferedReader(fileReader);
            String line;
            int i = 0;
            while ((line = br.readLine()) != null) {
                if (!line.contains("\"")) {
                    String[] lineSplit = line.split(delimiter);
                    para[i][0] = Double.parseDouble(lineSplit[0]);    // month
                    para[i][1] = 0;                                   // days per month
                    para[i][2] = Double.parseDouble(lineSplit[1]);    // transm
                    para[i][3] = Double.parseDouble(lineSplit[5]);    // direct
                    para[i][4] = Double.parseDouble(lineSplit[3]);    // diffuse
                    para[i][5] = Double.parseDouble(lineSplit[4]);    // global
                    para[i][6] = Double.parseDouble(lineSplit[2]);    // diffuse am
                    i++;
                }
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return para;
    }

}
