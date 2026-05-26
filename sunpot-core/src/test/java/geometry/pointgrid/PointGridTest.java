package geometry.pointgrid;

import com.sun.javafx.geom.Vec2d;
import db.*;
import geometry.BBox;
import org.ini4j.Ini;
import org.ini4j.IniPreferences;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.postgis.PGbox2d;
import tiling.TileManager;
import util.FilePath;
import util.TestConstants;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.prefs.Preferences;

@Ignore("Requires PostgreSQL database")
public class PointGridTest {

    // private members ----------------------------------------------------------
    private static Connection con;
    private static Preferences prefs;

    // Setup --------------------------------------------------------------------
    @BeforeClass
    public static void dbSetup() {

        // Parse ini
        String filename = TestConstants.TEST_SETTINGS_INI_PATH;
        Ini ini = null;
        try {
            ini = new Ini(new File(filename));

        } catch (IOException e) {
            e.printStackTrace();
        }

        prefs = new IniPreferences(ini);
        Preferences node = prefs.node(TestConstants.TEST_SETTINGS_DB_NODE_NAME);
        String hostname = node.get("hostname", null);
        int port = Integer.valueOf(node.get("port", null));
        String dbname = node.get("dbname", null);
        String username = node.get("username", null);
        String pwd = node.get("password", null);

        System.out.println("Parsed INI: " + username + "@" + hostname + ":" + port + "/" + dbname);

        // get Connection
        TestConnectionSetup.setupTestConnection(
          new TestConnection(hostname, port, dbname, username, pwd));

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
    public void setupDBTest() {
        boolean condition = false;
        try {
            PointGrid pg = new PointGrid(31468, 100, 0.15);
            PointGrid.setupDB(con);
            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertTrue("Setup functions for pointgrid failed", condition);

    }

    @Test
    public void makeWallPointsTest() {
        boolean condition = false;
        try {
            PointGrid pg = new PointGrid(31468, 100, 0.15);

            // Query full bbox from DB

            // Query all building IDs from DB
            int SRID = 25832;
            double tl = 100;
            double dgml = 1000;

            // Define full extent
            Vec2d ll = new Vec2d(0, 0);
            Vec2d ur = new Vec2d(1000, 1000);

            BBox fullExtent = new BBox(ll, ur);
            TileManager tm = new TileManager(SRID, tl, dgml, fullExtent);
            tm.makeTiles();
            tm.writeTilesToDB(con);


            PointGrid.setupDB(con);
            ArrayList<String> gmlids = new ArrayList<>();
            pg.makeWallPoints(con, 1, gmlids);

            condition = true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertTrue("Creation of WallPoints failed.", condition);

    }

    @Test
    public void makeRoofPointsTest() {
        boolean condition = false;
        try {

            // Query all building IDs from DB
            int SRID = 25832;
            double tl = 100;
            double dgml = 1000;

            // Define full extent
            Vec2d ll = new Vec2d(0, 0);
            Vec2d ur = new Vec2d(1000, 1000);

            BBox fullExtent = new BBox(ll, ur);
            TileManager tm = new TileManager(SRID, tl, dgml, fullExtent);
            tm.makeTiles();
            tm.writeTilesToDB(con);

            PointGrid pg = new PointGrid(SRID, 100, 0.15);

            PointGrid.setupDB(con);
            ArrayList<String> gmlids = new ArrayList<>();
            pg.makeRoofPoints(con, 1, gmlids);

            condition = true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        Assert.assertTrue("Creation of RoofPoints failed.", condition);

    }

    // private methods ----------------------------------------------------------
    private PGbox2d calcBBox() {
        PGbox2d pgBBox = null;
        ResultSet rs = DBController.getResultSet(con,
          SQLReader.readSQLFile(FilePath.EXTENT_total_area.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));
        try {
            while (rs.next()) {
                pgBBox = (PGbox2d) rs.getObject(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pgBBox;
    }

    private Set<Integer> getBldgIDs() {


        String query = "Select distinct building_root_id from building;";
        Set<Integer> set = new HashSet<>();

        Statement stmt;
        try {

            stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                set.add(rs.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return set;
    }
}
