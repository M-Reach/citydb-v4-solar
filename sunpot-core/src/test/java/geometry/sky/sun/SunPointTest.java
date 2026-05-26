
package geometry.sky.sun;

import calibration.NASACalibration;
import calibration.TableCalibrationValues;
import db.DBController;
import db.TestConnection;
import db.TestConnectionSetup;
import org.junit.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@Ignore("Requires PostgreSQL database")
public class SunPointTest {

    // private members ----------------------------------------------------------
    private static Connection con;
    private Sun sun;

    // Setup --------------------------------------------------------------------
    @BeforeClass
    public static void dbSetup() {

        String host = "";
        String dbname = "";
        String username = "";
        String pwd = "";
        int port = 5432;

        TestConnectionSetup.setupTestConnection(
          new TestConnection(host, port, dbname, username, pwd));

        con = DBController.getConnection();
        System.out.println("Initialized DB ressources.");
    }

    @AfterClass
    public static void finalizeDB() {
        DBController.close(con);
        System.out.println("Closed DB ressources.");
    }

    @Before
    public void makeSun() {
        int srid = 31468;
        double lat = 48.149016;
        double lon = 11.567445;
        int year = 2015;
        boolean isLeapYear = false;
        int stepDays = 1;
        float stepHours = 1f;
        int timezone = 1;

        sun = new Sun(srid, lat, lon, year, isLeapYear, stepDays, stepHours,
          timezone);
    }

    // Tests --------------------------------------------------------------------
    @Test
    public void createSunPointTest() {
        String sql = "SELECT count(*) from position_of_sun;";
        int rows = 0;
        boolean condition = false;

        try {

            sun.createTable(con);
            sun.setupDB(con);

            sun.makeSunpoints(con);
            sun.readSun(con);

            NASACalibration nc = new NASACalibration(0.3, 0.25);
            nc.run(con, sun);

            ResultSet rs = DBController.getResultSet(con, sql);

            rs.next();
            rows = rs.getInt(1);

            DBController.closeRsStmt(rs);

            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        assertTrue("SunPoint creation caused an exception.", condition == true);
        assertEquals(4456, rows, 0);

    }

    @Test
    public void readSunTest() {

        boolean condition = false;
        int rowcount = 0;
        ArrayList<SunPoint> list = new ArrayList<SunPoint>();

        try {
            createRadiationValuesTest();
            createSunPointTest();

            rowcount = DBController.countRows(con, "public", "position_of_sun");

            sun.readSun(con);

            list = sun.getPoints();

            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertTrue(condition);
        // 4304 rows with direct rad = null;
        Assert.assertEquals(rowcount, list.size(), 0);

    }

    @Test
    public void createRadiationValuesTest() {
        boolean condition = false;
        TableCalibrationValues cal = new TableCalibrationValues();
        int rowcount = 0;

        try {
            cal.makeCalibarionValues(con);
            rowcount = DBController.countRows(con, "public", "radiation_values");

            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertTrue(condition);
        Assert.assertEquals(12, rowcount, 0);
    }
}
