package geometry.sky.hemisphere;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import org.citydb.api.log.LogLevel;
import util.FilePath;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class Hemisphere {

    // private members ----------------------------------------------------------
    private int SRID = 0;
    private float stepAzimut = 0f;
    private double stepZenit = 0;
    private double angleOffset = 0;
    private double radius = 100000000.0;
    private ArrayList<HemispherePoint> points = null;
    private SunPotLogger spl = SunPotLogger.getInstance();

    // private fields -----------------------------------------------------------
    private static final String MAKE_HEMISPHERE_01 = "SELECT " + DBSchemaName.MASTER_SCHEMA_NAME + ".sky_halfdome(?,?,?,?,?);";
    private static final String READ_HEMISPHERE = "SELECT hemisphere_id, x, y, z, area, azimut, zenit, weight_diff FROM " +
      DBSchemaName.MASTER_SCHEMA_NAME + ".hemisphere;";

    // constructor --------------------------------------------------------------
    public Hemisphere(int sRID, float stepAzimut, double stepZenit,
                      double angleOffset) {
        super();
        SRID = sRID;
        this.stepAzimut = stepAzimut;
        this.stepZenit = stepZenit;
        this.angleOffset = angleOffset;
    }

    public Hemisphere(int sRID, float stepAzimut, double stepZenit, double radius,
                      double angleOffset) {
        super();
        SRID = sRID;
        this.stepAzimut = stepAzimut;
        this.stepZenit = stepZenit;
        if (radius > 0.0)
            this.radius = radius;
        this.angleOffset = angleOffset;
    }

    // public methods -----------------------------------------------------------
    // public methods - database related ---------------------------------------
    public void setupDB(Connection con) {


        // setup functions
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_SKYHALFDOME.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));

        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.SQLFKT_MidPointZMin.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
    }

    public void makeHemisphere(Connection con) {

        Object[] args = {stepAzimut, stepZenit, angleOffset, radius, SRID};

        DBController.getResultSetPrepared(con, MAKE_HEMISPHERE_01, args);

        DBController.executePreparedUpdate(con,
          SQLReader.readSQLFile(FilePath.CALL_MAKE_HEMISPHERE.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));

        // DBController.executeUpdate( con, SQLReader.readSQLFile(
        // new File( FilePath.CREATE_INDEX_hemisphere.getPath() ) ) );
    }

    public void createTable(Connection con) {
        DBController.executeUpdate(con,
          SQLReader.readSQLFile(FilePath.CREATE_TABLE_HEMISPHERE.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
    }

    public void readHemisphere(Connection con) {
        int rowcount;
        // lazy init points array list
        if (points == null) {
            rowcount = DBController.countRows(con,
              DBSchemaName.MASTER_SCHEMA_NAME, "hemisphere");
            points = new ArrayList<>(rowcount);
        }

        ResultSet rs = DBController.getResultSet(con, READ_HEMISPHERE);

        try {

            while (rs.next()) {
                points.add(new HemispherePoint(rs.getInt(1), rs.getDouble(2),
                  rs.getDouble(3), rs.getDouble(4), rs.getFloat(5),
                  rs.getFloat(6), rs.getFloat(7), rs.getDouble(8)));
            }

            DBController.closeRsStmt(rs);

        } catch (SQLException e) {
            spl.log(LogLevel.WARN, "Cannot read Hemisphere", e);
        }
    }

    public ArrayList<HemispherePoint> getPoints() {
        return points;
    }

    // getter -------------------------------------------------------------------
    public int getSRID() {
        return SRID;
    }

    public float getStepAzimut() {
        return stepAzimut;
    }

    public double getStepZenit() {
        return stepZenit;
    }

    public double getAngleOffset() {
        return angleOffset;
    }

    // setter -------------------------------------------------------------------
    public void setPoints(ArrayList<HemispherePoint> points) {
        this.points = points;
    }

    public void setSRID(int sRID) {
        SRID = sRID;
    }

    public void setStepAzimut(float stepAzimut) {
        this.stepAzimut = stepAzimut;
    }

    public void setStepZenit(double stepZenit) {
        this.stepZenit = stepZenit;
    }

    public void setAngleOffset(double angleOffset) {
        this.angleOffset = angleOffset;
    }
}
