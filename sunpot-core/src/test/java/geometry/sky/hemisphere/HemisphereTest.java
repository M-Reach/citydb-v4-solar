
package geometry.sky.hemisphere;

import db.DBController;
import db.TestConnection;
import db.TestConnectionSetup;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@Ignore("Requires PostgreSQL database")
public class HemisphereTest {

    // private members ----------------------------------------------------------
    private static Connection con;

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

    // Tests --------------------------------------------------------------------
    @Test
    public void createHemisphereTest() {
        String sql = "select count(*) from hemisphere;";
        int rows = 0;
        boolean condition = false;
        try {

            Hemisphere h = new Hemisphere(31468, 0.21f, 0.157, 0.05);

            System.out.println("AutoCommit:\t" + con.getAutoCommit());

            h.setupDB(con);
            h.createTable(con);
            h.makeHemisphere(con);

            ResultSet rs = DBController.getResultSet(con, sql);

            rs.next();
            rows = rs.getInt(1);

            DBController.closeRsStmt(rs);

            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        assertTrue("Hemisphere creation caused an exception.", condition == true);
        assertEquals("Wrong number of rows in table hemisphere", 193, rows, 0);
    }

    @Test
    public void readHemisphereTest() {

        boolean condition = false;
        int rowcount = 0;
        ArrayList<HemispherePoint> list = new ArrayList<HemispherePoint>();

        try {
            createHemisphereTest();

            Hemisphere h = new Hemisphere(31468, 0.21f, 0.157, 0.05);

            rowcount = DBController.countRows(con, "public", "hemisphere");

            h.readHemisphere(con);

            list = h.getPoints();

            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertTrue(condition);
        Assert.assertEquals(rowcount, list.size(), 0);
    }
}
