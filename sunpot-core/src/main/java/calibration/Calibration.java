package calibration;

import db.DBController;
import db.DBSchemaName;
import geometry.sky.sun.Sun;
import geometry.sky.sun.SunPoint;
import util.ErrorHandler;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static util.Constants.SOLAR_CONSTANT_kWhm2;

public class Calibration {

    private SunPotLogger spl = SunPotLogger.getInstance();

    private double[][] params = new double[12][7];
    // params[][0] // month
    // params[][1] // dayspermonth
    // params[][2] // transm
    // params[][3] // direct
    // params[][4] // diffuse
    // params[][5] // global
    // params[][6] // diffuse am

    private double transmissivityInitialValue = 0.3;
    private double linearInterpolationMax = 0.001;
    private double tolerance_percent = 0.25;
    private int[] cntIterations = new int[12];
    private int[] months = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

    private CalibrationData calibrationData;

    /**
     * Initializes the calibration
     */
    public Calibration() {
    }

    /**
     * Initializes the calibration
     *
     * @param tolerance_percent Tolerance in [%] for the calibration to stop.
     */
    public Calibration(double tolerance_percent) {
        this.tolerance_percent = tolerance_percent;
    }

    /**
     * Initializes he calibration
     *
     * @param transmsivityInitialValue Initial transmissivity value at the start of the calibration.
     * @param tolerance_percent        olerance in [%] for the calibration to stop.
     */
    public Calibration(double transmsivityInitialValue,
                       double tolerance_percent) {
        this.tolerance_percent = tolerance_percent;
        this.transmissivityInitialValue = transmsivityInitialValue;
    }

    /**
     * Initializes the calibration
     *
     * @param transmsivityInitialValue Initial transmissivity value at the start of the calibration.
     * @param tolerance_percent        olerance in [%] for the calibration to stop.
     * @param linearInterpolationMax   Upper boundary for linear interpolation of new transmissivity
     *                                 values during calibration.
     */
    public Calibration(double transmsivityInitialValue, double tolerance_percent,
                       double linearInterpolationMax) {
        this.transmissivityInitialValue = transmsivityInitialValue;
        this.tolerance_percent = tolerance_percent;
        this.linearInterpolationMax = linearInterpolationMax;
    }

    /**
     * Loads a parameter set for the calibration. The parameters can either be
     * already adjusted to the current Sun, or need to be re-calibrated. To use
     * this method, the CalibrationParameter needs to be specified before via
     * setParameterReadmethod(...)
     */
    public void loadParameters() {
        params = calibrationData.readParameters();
    }

    /**
     * Runs a calibration of parameters to make them fit for the given Sun
     *
     * @param sun Sun containing SunPoints from which are none below the horizon
     */
    public void runCalibration(Sun sun, Connection con) {

        spl.info("Running calibration for location LAT, LON: " + sun.getLatitude() + ", " + sun.getLongitude());

        // compute directRad for each month
        // compare direct rad with soll values from nasa array
        double difftemp = 0;
        double[] directRadIs = new double[12];
        double[][] diff = new double[12][2];

        // store in a array how many days are used in each month
        // used are only the actual days, which have at least one SunPoint
        int[] monthDays = new int[12];

        for (SunPoint sp : sun.getPoints()) {
            monthDays[sp.getMonth() - 1]++;
        }

        // set initial values
        for (int i = 0; i < 12; i++) {
            params[i][0] = i + 1;
            params[i][1] = monthDays[i];
            params[i][2] = transmissivityInitialValue;
        }

        boolean error = false;

        // for every month
        for (int month = 0; month < 12; month++) {

            if (error)
                break;

            // check if that month has days
            if (monthDays[month] > 0) {
                int iterationsCount = 0;
                do {
                    cntIterations[month]++;

                    // compute directRad IST with current transm
                    // jeder Punkt bekommt directRad anhand der params für jeden Monat
                    for (SunPoint sp : sun.getPoints()) {
                        sp.setDirectRad(directRad(sp.getZenit(),
                          params[sp.getMonth() - 1][2], sp.getOptPathLength()));
                        // if ( sp.getDirectRad() != sp.getDirectRad() ) {
                        // System.out.println( "NaN" );
                        // }
                    }

                    // sum up directRad per month
                    directRadIs[month] = sumDirectRad(month, sun);

                    // compare IS and SOLL and set new transm
                    // SOLL - (IST / daysPerMonth)
                    // difftemp = para[month][3] - directRadIs[month] / para[month][1];
                    difftemp = params[month][3] - directRadIs[month] / months[month];
                    diff[month][0] = difftemp;
                    diff[month][1] = (Math.abs(difftemp) / params[month][3]) * 100;

                    // System.out.println( "Month: " + month + " Diff: " + diff[month][1]
                    // + " Tolerance: " + tolerance_percent );

                    // stop iteration if diff_proz < tolerance
                    if (diff[month][1] <= tolerance_percent)
                        break;

                    // double a = interpolateTransmissivity( diff[month] );
                    // System.out.println( a );
                    params[month][2] += interpolateTransmissivity(diff[month]);

                    if (iterationsCount > 1000) {
                        spl.error("--> More than 1000 iterations for month "
                          + month + ". Aborting calibration...-> Consider using a smaller linearInterpolationMax");
                        error = true;
                        break;
                    }
                    iterationsCount++;
                } while (true);
            }
        }

        StringBuilder stb = new StringBuilder();
        stb.append("\r\n-- Calibration parameters ---------\r\n");
        stb.append(
          "| Month | Days/Month | Transmissivity | Direct | Diffuse | Global | Diffuse Amount | Iterations |\r\n");
        for (int i = 0; i < 12; i++) {
            stb.append(String.format(
              "| %5d | %10d | %14f | %6.2f | %7.2f | %6.2f | %14f | %10d |\r\n",
              (int) params[i][0], (int) params[i][1], params[i][2], params[i][3],
              params[i][4], params[i][5], params[i][6], cntIterations[i]));
        }
        spl.info(stb.toString());

        StringBuilder logInfo = new StringBuilder();
        logInfo.append("Sun Calibration successful\r\n");
        int iterMax = 0;
        for (int i = 0; i < 12; i++) {
            if (cntIterations[i] > iterMax) {
                iterMax = cntIterations[i];
            }
        }
        logInfo.append("Max number of iterations: " + iterMax + "\r");
        spl.info(logInfo.toString());

        // write calibration to DB
        writeCalibrationToDB(con);

        // recalc position of sun
        sun.createTable(con);
        sun.makeSunpoints(con);
    }

    /**
     * Sums up the direct radiation for a given month
     *
     * @param month
     * @param sun
     * @return
     */
    private double sumDirectRad(int month, Sun sun) {
        // for ( SunPoint sp : sun.getPoints() ) {
        // if ( sp.getDirectRad() != sp.getDirectRad() ) {
        // System.out.println( "NaN" );
        // }
        // }
        double a = sun.getPoints().parallelStream()
          .filter(e -> e.getMonth() == month + 1)
          .mapToDouble(SunPoint::getDirectRad).sum();
        return a;
    }

    /**
     * Linear interpolation between 0 and linInterp to return new transmissivity
     * value
     *
     * @param vals
     * @return interpolated value
     */
    private double interpolateTransmissivity(double[] vals) {

        // set sign
        double sign = 1;
        if (vals[0] < 0)
            sign = -1;

        // return new transm depending on diff % and sign
        return linearInterpolationMax * vals[1] * sign;
    }

    /**
     * Calculates the direct radiation for a SunPoint
     *
     * @param zenit
     * @param transmissivity
     * @param optPathLength
     * @return
     */
    private double directRad(double zenit, double transmissivity,
                             double optPathLength) {
        double ret = 0.0;
        if (optPathLength < 25) {
            ret = Math.cos(zenit)
              * Math.pow(Math.abs(transmissivity), optPathLength)
              * SOLAR_CONSTANT_kWhm2;
        }
        // if ( transmissivity < 0 ) {
        // System.out.println( transmissivity );
        // }
        return ret;
    }

    public void writeCalibrationToDB(Connection con) {

        String sql = "update " + DBSchemaName.MASTER_SCHEMA_NAME + ".radiation_values r " +
          "set transm = ?, diff_amount = ?, diff_radiation_soll = ?, global_radiation_soll = ?, " +
          "direct_radiation_soll = ? where r.month = ?;";

        PreparedStatement pst = null;
        try {

            if (con.getAutoCommit())
                con.setAutoCommit(false);

            pst = con.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {

                // nasaData[][0] // month
                // nasaData[][1] // dayspermonth
                // nasaData[][2] // transm
                // nasaData[][3] // direct
                // nasaData[][4] // diffuse
                // nasaData[][5] // global
                // nasaData[][6] // diffuse am

                pst.setDouble(1, params[i][2]);
                pst.setDouble(2, params[i][6]);
                pst.setDouble(3, params[i][4]);
                pst.setDouble(4, params[i][5]);
                pst.setDouble(5, params[i][3]);
                pst.setInt(6, (int) params[i][0]);

                pst.executeUpdate();
            }

            con.commit();

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        } finally {
            DBController.close(pst);
        }
//        DBController.close(con);
    }

    public void readCalibrationFromDB(Connection con) {
        String sql = "select r.month, days.days, r.transm, r.direct_radiation_soll, "
          + "r.diff_radiation_soll, r.global_radiation_soll, r.diff_amount from "
          + "(select s.month, count(distinct day) days from "
          + DBSchemaName.MASTER_SCHEMA_NAME + ".position_of_sun s group by s.month ) days, "
          + DBSchemaName.MASTER_SCHEMA_NAME + ".radiation_values r where r.month = days.month;";
        ResultSet rs = DBController.getResultSet(con, sql);

        try {
            while (rs.next()) {
                params[rs.getInt(1) - 1][0] = rs.getInt(1);        // month
                params[rs.getInt(1) - 1][1] = rs.getInt(2);        // dayspermonth
                params[rs.getInt(1) - 1][2] = rs.getDouble(3);     // transm
                params[rs.getInt(1) - 1][3] = rs.getDouble(4);     // direct
                params[rs.getInt(1) - 1][4] = rs.getDouble(5);     // diffuse
                params[rs.getInt(1) - 1][5] = rs.getDouble(6);     // global
                params[rs.getInt(1) - 1][6] = rs.getDouble(7);     // diffuse am
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
    }

    public void generateCalibrationData() {

    }

    public double[][] getParams() {
        return params;
    }

    public void setParams(double[][] params) {
        this.params = params;
    }

    public void setParameterObtainMethod(
      CalibrationData calibrationData) {
        this.calibrationData = calibrationData;
    }
}
