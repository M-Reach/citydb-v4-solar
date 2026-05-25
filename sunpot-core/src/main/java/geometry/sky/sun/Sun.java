package geometry.sky.sun;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import util.ErrorHandler;
import util.FilePath;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

public class Sun {
    // private fields -----------------------------------------------------------
    private int srid = 0;
    private double latitude = 0;
    private double longitude = 0;
    private int year = 2015;
    private boolean isLeapYear = false;
    private int stepDays = 1;
    private float stepHours = 1;
    private int timezone = 1;
    private double radius = 100000000.0;

    private static final String MAKE_SUNPOINTS = "SELECT " + DBSchemaName.MASTER_SCHEMA_NAME +
      ".sunpoints(?,?,?,?,?,?,?,?,?);";

    private static final String READ_SUNPOINTS = "SELECT idx, x, y, z, azimuth, zenith," +
      " m, direct_rad, diffuse_rad, direct_rad_horiz, " +
      "diff_rad_horiz, month FROM " + DBSchemaName.MASTER_SCHEMA_NAME +
      ".position_of_sun WHERE direct_rad IS NOT null;";

    private ArrayList<SunPoint> points = null;

    // constructor --------------------------------------------------------------
    public Sun(int srid, double latitude, double longitude, int year,
               boolean isLeapYear, int stepDays, float stepHours, int timezone) {
        super();
        this.srid = srid;
        this.latitude = latitude;
        this.longitude = longitude;
        this.year = year;
        this.isLeapYear = isLeapYear;
        this.stepDays = stepDays;
        this.stepHours = stepHours;
        this.timezone = timezone;
    }

    public Sun(int srid, double latitude, double longitude, int year,
               boolean isLeapYear, int stepDays, float stepHours, int timezone,
               double radius) {
        super();
        this.srid = srid;
        this.latitude = latitude;
        this.longitude = longitude;
        this.year = year;
        this.isLeapYear = isLeapYear;
        this.stepDays = stepDays;
        this.stepHours = stepHours;
        this.timezone = timezone;
        if (radius > 0.0)
            this.radius = radius;
    }

    // public methods -----------------------------------------------------------
    public void setupDB(Connection con) {
        // setup functions
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_SUNPOINTS.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));

        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_SUNPOSITIONS.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
    }

    // TODO Sind fuer step_day, step_hour auch werte < 1 moeglich?
    // TODO Tabelle pos of sun: Stunden wert 0 == strahlung von 0 bis 1 Uhr?

    public void makeSunpoints(Connection con) {

        Object[] args = {year, isLeapYear, stepDays, stepHours, latitude,
          longitude, timezone, radius, srid};

        DBController.getResultSetPrepared(con, MAKE_SUNPOINTS, args);

        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.CALL_MAKE_SUNPOINTS.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));

        // create indices
        DBController.executeUpdate(con, SQLReader
          .readSQLFile(FilePath.CREATE_INDEX_position_of_sun.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
    }

    public void createTable(Connection con) {
        DBController.executeUpdate(con, SQLReader
          .readSQLFile(FilePath.CREATE_TABLE_POSITION_OF_SUN.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
    }

    public void readSun(Connection con) {
        int rowcount;
        // lazy init points array list
        if (points == null) {
            rowcount = DBController.countRows(con, DBSchemaName.MASTER_SCHEMA_NAME, "position_of_sun");
            points = new ArrayList<>(rowcount);
        } else {
            points.clear();
        }

        ResultSet rs = DBController.getResultSet(con, READ_SUNPOINTS);

        try {

            while (rs.next()) {
                points.add(
                  new SunPoint(rs.getInt(1), rs.getDouble(2), rs.getDouble(3),
                    rs.getDouble(4), rs.getFloat(5), rs.getFloat(6),
                    rs.getDouble(7), rs.getDouble(8), rs.getDouble(9),
                    rs.getDouble(10), rs.getDouble(11), rs.getInt(12)));
            }

            DBController.closeRsStmt(rs);

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e, READ_SUNPOINTS);
        }
    }

    /**
     * Returns the sum of the diffuse radiation for the whole year.
     *
     * @return diffuse radiation in kWh/m2/year or 0.
     */
    public double diffuseRadYear() {
        if (points == null)
            return 0;
        return points.stream().mapToDouble(a -> a.getDiffuseRad()).sum();
    }

    /**
     * Returns the sum of the diffuse radiation for a given month.
     *
     * @param month If <code>month</code> is <= 0 or > 12 zero is returned.
     * @return diffuse radiation in kWh/m2/month or 0.
     */
    public double diffuseRadMonth(int month) {
        if (points == null)
            return 0;
        if (month <= 0 || month > 12)
            return 0;
        return points.stream().filter(e -> e.getMonth() == month)
          .mapToDouble(a -> a.getDiffuseRad()).sum();
    }

    public Map<Integer, Double> diffuseRadMonths() {
        Map<Integer, Double> map = points.parallelStream()
          .collect(Collectors.groupingByConcurrent(sp -> sp.getMonth(),
            Collectors.summingDouble(sp -> sp.getDiffuseRad())));
        return map;

    }

    // getter -------------------------------------------------------------------
    public ArrayList<SunPoint> getPoints() {
        return points;
    }

    public int getSrid() {
        return srid;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public int getYear() {
        return year;
    }

    public boolean isLeapYear() {
        return isLeapYear;
    }

    public int getStepDays() {
        return stepDays;
    }

    public float getStepHours() {
        return stepHours;
    }

    public int getTimezone() {
        return timezone;
    }
}
