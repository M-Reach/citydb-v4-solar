package calibration.source;

import calibration.CalibrationData;
import util.FilePath;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class CSVNASAData implements CalibrationData {

    private int latitude;
    private int longitude;
    private double[][] nasaData = new double[12][7];

    /**
     * Retrieves the calibration parameters for global and diffuse radiation from
     * a NASA-csv file with a grid resolution of 1°. The availible data range is
     * from -90° to 90° latitude and -180° to 180° longitude.
     *
     * @param latitude
     * @param longitude
     */
    public CSVNASAData(double latitude, double longitude) {

        // convert to values from csv
        // midpoint in csv = +0.5 of the coordinate
        // so it should retrieve the correct parcel now
        latitude = Math.floor(latitude);
        longitude = Math.floor(longitude);
        if (latitude >= 90)
            latitude = 89;
        if (longitude >= 180)
            longitude = 179;
        this.latitude = (int) latitude;
        this.longitude = (int) longitude;
    }

    @Override
    public double[][] readParameters() {
        double[] lineDataDiffuse = readParameterLine(CSVNASAData.class.getClassLoader().getResourceAsStream(FilePath.GET_CSV_CALIBRATION_DIFFUSE.getPath()),
          latitude, longitude);
        double[] lineDataGlobal = readParameterLine(CSVNASAData.class.getClassLoader().getResourceAsStream(FilePath.GET_CSV_CALIBRATION_GLOBAL.getPath()),
          latitude, longitude);

        for (int i = 0; i < 12; i++) {
            nasaData[i][4] = lineDataDiffuse[i];
            nasaData[i][5] = lineDataGlobal[i];
        }
        calcDirectRadDiffuseAmount();
        return nasaData;
    }

    private double[] readParameterLine(InputStream is, int latitude,
                                       int longitude) {
        double[] lineData = new double[12];
        try {
//            FileReader fileReader = new FileReader();
            InputStreamReader isr = new InputStreamReader(is, StandardCharsets.UTF_8);
            BufferedReader br = new BufferedReader(isr);
            String line;
            String[] lineSplit;

            // remove header lines
            for (int i = 0; i < 14; i++) {
                br.readLine();
            }
            while ((line = br.readLine()) != null) {
                lineSplit = line.split(" ");

                // correct line has been found
                if (Integer.parseInt(lineSplit[0]) == latitude
                  && Integer.parseInt(lineSplit[1]) == longitude) {

                    for (int i = 0; i < 12; i++) {
                        lineData[i] = Double.parseDouble(lineSplit[i + 2]);
                    }
                }
            }
            br.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lineData;
    }

    /**
     * Compute directRad and diffuseAmount
     */
    private void calcDirectRadDiffuseAmount() {
        for (int i = 0; i < nasaData.length; i++) {
            // directRad
            nasaData[i][3] = nasaData[i][5] - nasaData[i][4];
            // diffuse Amount
            nasaData[i][6] = nasaData[i][4] / nasaData[i][5];
        }
    }
}
