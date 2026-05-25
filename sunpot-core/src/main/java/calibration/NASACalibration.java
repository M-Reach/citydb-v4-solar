package calibration;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import geometry.sky.sun.Sun;
import geometry.sky.sun.SunPoint;
import org.citydb.api.log.LogLevel;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import util.Constants;
import util.ErrorHandler;
import util.FilePath;
import util.log.SunPotLogger;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


public class NASACalibration implements Constants {

    // private fields -----------------------------------------------------------
    private double[][] nasaData = new double[12][7];
    // nasaData[][0] // month
    // nasaData[][1] // dayspermonth
    // nasaData[][2] // transm
    // nasaData[][3] // direct
    // nasaData[][4] // diffuse
    // nasaData[][5] // global
    // nasaData[][6] // diffuse am

    private int[][] cntIterations = new int[12][2];
    private double linearInterpolationMax = 0.001;
    private double transmsivityInitialValue = 0.3;
    private double tolerance_percent = 0.25;
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    public NASACalibration() {
    }

    /**
     * @param tolerance_percent Tolerance in [%] for the calibration to stop.
     */
    public NASACalibration(double tolerance_percent) {
        this();
        this.tolerance_percent = tolerance_percent;
    }

    /**
     * @param transmsivityInitialValue Initial transmissivity value at the start of the calibration.
     * @param tolerance_percent        olerance in [%] for the calibration to stop.
     */
    public NASACalibration(double transmsivityInitialValue,
                           double tolerance_percent) {
        this(tolerance_percent);
        this.transmsivityInitialValue = transmsivityInitialValue;
    }

    /**
     * @param transmsivityInitialValue Initial transmissivity value at the start of the calibration.
     * @param tolerance_percent        olerance in [%] for the calibration to stop.
     * @param linearInterpolationMax   Upper boundary for linear interpolation of new transmissivity
     *                                 values during calibration.
     */
    public NASACalibration(double transmsivityInitialValue,
                           double tolerance_percent, double linearInterpolationMax) {
        this(transmsivityInitialValue, tolerance_percent);
        this.linearInterpolationMax = linearInterpolationMax;
    }

    // public methods -----------------------------------------------------------
    public void run(Connection con, Sun sun) {

        // write table radiation values on DB
        TableCalibrationValues tab = new TableCalibrationValues();
        tab.makeCalibarionValues(con);

        // read data from DB
        readNASAfromDB(con);

        // set transm to initial value
        setInitialTransm();

        // read nasa SOLL data from nasa webpage
        readNASAdataHTTP(sun.getLatitude(), sun.getLongitude());

        // compute directRad for each month
        // compare direct rad with soll values from nasa array
        double difftemp = 0;
        double[] directRadIs = new double[12];
        double[][] diff = new double[12][2];

        // for every month
        for (int month = 0; month < nasaData.length; month++) {
            cntIterations[month][0] = month + 1;
            do {
                cntIterations[month][1]++;

                // compute directRad IST with current transm
                for (SunPoint sp : sun.getPoints()) {
                    sp.setDirectRadHoriz(directRadHoriz(sp.getZenit(),
                      nasaData[month][2], sp.getOptPathLength()));
                }

                // sum up directRad per month
                directRadIs[month] = sumDirectRad(month, sun);

                // compare IS and SOLL and set new transm
                // SOLL - (IST / daysPerMonth)
                difftemp = nasaData[month][3] - directRadIs[month] / nasaData[month][1];
                diff[month][0] = difftemp;
                diff[month][1] = (Math.abs(difftemp) / nasaData[month][3]) * 100;

                // stop iteration if diff_proz < tolerance
                if (diff[month][1] <= tolerance_percent)
                    break;

                nasaData[month][2] += interpolateTransmissivity(diff[month]);
            } while (true);
        }

        // Log iteration stats
        StringBuilder stb = new StringBuilder();
        stb.append("-- NASA calibartion iteration count ---------\n");
        for (int i = 0; i < cntIterations.length; i++) {
            stb.append(String.format("Month %02d %5d\n", cntIterations[i][0],
              cntIterations[i][1]));
        }

        spl.debug(stb.toString());

        // write new calib vals to DB
        writeNASADataToDB();

        // recalc position of sun
        sun.createTable(con);
        sun.makeSunpoints(con);

        try {
            con.commit();
        } catch (SQLException e) {
            spl.log(LogLevel.ERROR, "Database commit went wrong.", e);
        }
    }

    /**
     * Allow for validating a NASA calibration with a given tolerance value.
     *
     * @param con       database <code>Connection</code>
     * @param tolerance <code>double</code> absolute tolerance
     * @return <code>true</code> or <code>false</code>
     * @throws InvalidNASACalibrationException
     */
    public boolean isValidCalibration(Connection con, double tolerance)
      throws InvalidNASACalibrationException {

        double tol = Math.abs(tolerance);
        double flagDirectRad = 0;
        double flagDiffuseRad = 0;
        String query = SQLReader
          .readSQLFile(FilePath.CHECK_calibration_values.getPath(), DBSchemaName.MASTER_SCHEMA_NAME);
        ResultSet rs = DBController.getResultSet(con, query);

        try {

            while (rs.next()) {
                double tmpDirectRadDiff = Math.abs(rs.getDouble(2));
                if (tmpDirectRadDiff > tol)
                    flagDirectRad = tmpDirectRadDiff;

                double tmpDiectRadDiff = Math.abs(rs.getDouble(3));
                if ((Math.abs(rs.getDouble(3)) > tol))
                    flagDiffuseRad = tmpDiectRadDiff;
            }

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, query);
            throw new InvalidNASACalibrationException();
        }

        boolean diffRad = true;
        boolean dirRad = true;

        if (flagDiffuseRad > tol) {
            diffRad = false;
            throw new InvalidNASACalibrationException(
              String.format("DiffuseRadDiff = %6.3f \t Tolerance = %6.3f",
                flagDiffuseRad, tol));
        }

        if (flagDirectRad > tol) {
            dirRad = false;
            throw new InvalidNASACalibrationException(String.format(
              "DirectRadDiff = %6.3f \t Tolerance = %6.3f", flagDirectRad, tol));
        }

        return (diffRad && dirRad);

    }

    // private methods ----------------------------------------------------------
    private double directRadHoriz(double zenit, double transmissivity,
                                  double optPathLength) {
        double ret = 0.0;
        if (optPathLength < 25) {
            ret = Math.cos(zenit) * Math.pow(transmissivity, optPathLength)
              * SOLAR_CONSTANT_kWhm2;
        }
        return ret;
    }

    private void readNASAfromDB(Connection con) {
        String sql = "select r.month, days.days, r.transm, r.direct_radiation_soll, "
          + "r.diff_radiation_soll, r.global_radiation_soll, r.diff_amount from "
          + "(select s.month, count(distinct day) days from "
          + DBSchemaName.MASTER_SCHEMA_NAME + ".position_of_sun s group by s.month ) days, "
          + DBSchemaName.MASTER_SCHEMA_NAME + ".radiation_values r where r.month = days.month;";
        ResultSet rs = DBController.getResultSet(con, sql);

        try {
            while (rs.next()) {
                nasaData[rs.getInt(1) - 1][0] = rs.getInt(1);        // month
                nasaData[rs.getInt(1) - 1][1] = rs.getInt(2);        // dayspermonth
                nasaData[rs.getInt(1) - 1][2] = rs.getDouble(3);     // transm
                nasaData[rs.getInt(1) - 1][3] = rs.getDouble(4);     // direct
                nasaData[rs.getInt(1) - 1][4] = rs.getDouble(5);     // diffuse
                nasaData[rs.getInt(1) - 1][5] = rs.getDouble(6);     // global
                nasaData[rs.getInt(1) - 1][6] = rs.getDouble(7);     // diffuse am
            }
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
    }

    private double sumDirectRad(int month, Sun sun) {
        return sun.getPoints().parallelStream()
          .filter(e -> e.getMonth() == month + 1)
          .mapToDouble(SunPoint::getDirectRadHoriz).sum();
    }

    private void setInitialTransm() {
        for (int i = 0; i < nasaData.length; i++) {
            nasaData[i][2] = transmsivityInitialValue;
        }
    }

    /**
     * Linear interpolation between 0 and linInterp to return new transmissivity
     * value
     *
     * @param vals
     * @return
     */
    private double interpolateTransmissivity(double[] vals) {

        // set sign
        double sign = 1;
        if (vals[0] < 0)
            sign = -1;

        // return new transm depending on diff % and sign
        return linearInterpolationMax * vals[1] * sign;
    }

    private void writeNASADataToDB() {
        Connection con = DBController.getConnection();

        String sql = "update " + DBSchemaName.MASTER_SCHEMA_NAME
          + ".radiation_values r set transm = ?, diff_amount = ?, diff_radiation_soll = ?, "
          + "global_radiation_soll = ?, direct_radiation_soll = ? where r.month = ?;";

        PreparedStatement pst = null;
        try {

            if (con.getAutoCommit())
                con.setAutoCommit(false);

            pst = con.prepareStatement(sql);

            for (int i = 0; i < nasaData.length; i++) {

                // nasaData[][0] // month
                // nasaData[][1] // dayspermonth
                // nasaData[][2] // transm
                // nasaData[][3] // direct
                // nasaData[][4] // diffuse
                // nasaData[][5] // global
                // nasaData[][6] // diffuse am

                pst.setDouble(1, nasaData[i][2]);
                pst.setDouble(2, nasaData[i][6]);
                pst.setDouble(3, nasaData[i][4]);
                pst.setDouble(4, nasaData[i][5]);
                pst.setDouble(5, nasaData[i][3]);
                pst.setInt(6, (int) nasaData[i][0]);

                pst.executeUpdate();
            }

            con.commit();

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        } finally {
            DBController.close(pst);
        }
        DBController.close(con);
    }

    /**
     * Parses NASA 22 year avg. vals from HTML
     *
     * @param latitude  LAT
     * @param longitude LON
     */
    private void readNASAdataHTTP(double latitude, double longitude) {
        // URL
        String urlToRead = "https://eosweb.larc.nasa.gov/cgi-bin/sse/grid.cgi?&num=192139&lat="
          + latitude
          + "&submit=Submit&veg=17&sitelev=&email=skip@larc.nasa.gov&p=grid_id&p=swv_dwn&p=exp_dif&step=2&lon="
          + longitude;

        // String for matching table in returned html
        String tableAttrSummaryGlobalRad = "^Monthly Averaged Insolation Incident On A Horizontal Surface.*$";
        String tableAttrSummaryDiifuseRad = "^Monthly Averaged Diffuse Radiation Incident On A Horizontal Surfac.*$";
        String rowFirstColContentPattern = "(?i)^22-year Average [^k]{1}.*$";

        try {
            Document doc = Jsoup.connect(urlToRead).get();

            // Read globalRadiation
            Elements tables = doc.getElementsByAttributeValueMatching("summary",
              tableAttrSummaryGlobalRad).select("table");

            // for all tables with matiching summary attribute
            for (Element table : tables) {
                Elements tableRows = table.select(":not(thead) tr");

                // for all table rows
                for (Element tableRow : tableRows) {
                    // with matching first col content
                    // System.out.println( tableRow.select( "td" ).text() );
                    if (tableRow.select("td").text()
                      .matches(rowFirstColContentPattern)) {
                        Elements tableCells = tableRow.select("td");
                        int cnt = 0;
                        // for all tableCell in matching row
                        for (Element tableCell : tableCells) {
                            if (cnt > 0 && cnt <= 12) {
                                nasaData[cnt - 1][5] = Double.parseDouble(tableCell.text());
                            }
                            cnt++;
                        }
                    }
                }
            }

            // Read diffuse radiation
            tables = doc.getElementsByAttributeValueMatching("summary",
              tableAttrSummaryDiifuseRad).select("table");

            // for all tables with matiching summary attribute
            for (Element table : tables) {
                Elements tableRows = table.select(":not(thead) tr");

                // for all table rows
                for (Element tableRow : tableRows) {
                    // with matching first col content
                    if (tableRow.select("td").text()
                      .matches(rowFirstColContentPattern)) {
                        Elements tableCells = tableRow.select("td");
                        int cnt = 0;
                        // for all tableCell in matching row
                        for (Element tableCell : tableCells) {
                            if (cnt > 0 && cnt <= 12) {
                                nasaData[cnt - 1][4] = Double.parseDouble(tableCell.text());
                            }
                            cnt++;
                        }
                    }
                }
            }

        } catch (IOException e) {
            spl.log(LogLevel.ERROR,
              "NASA Server may no be reachable. Check https://eosweb.larc.nasa.gov for further details.",
              e);
            System.exit(1);
        }
        calcDirectRadDiffuseAmount();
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
