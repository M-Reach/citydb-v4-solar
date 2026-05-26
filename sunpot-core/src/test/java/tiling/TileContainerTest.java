package tiling;

import cluster.ProcessingStatus;
import cluster.WorkerInfo;
import com.sun.javafx.geom.Vec3d;
import db.DBController;
import db.TestConnection;
import db.TestConnectionSetup;
import geometry.BBox;
import org.ini4j.Ini;
import org.ini4j.IniPreferences;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import util.TestConstants;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.util.prefs.Preferences;

@Ignore("Requires PostgreSQL database")
public class TileContainerTest {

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

    @Test
    public void setProcessingStatusTest() {
        BBox surfaceTileBBox = new BBox(new Vec3d(0, 0, 0), new Vec3d(100, 100, 0));
        BBox intersectionTileBBox = new BBox(new Vec3d(-100, -100, 0), new Vec3d(200, 200, 0));
        BBox dgmTileBBox = new BBox(new Vec3d(-1000, -1000, 0), new Vec3d(1100, 1100, 0));

        TileContainer tc = new TileContainer(
          1,
          new SurfaceTile(surfaceTileBBox),
          new IntersectionTile(intersectionTileBBox),
          new DgmTile(dgmTileBBox),
          new WorkerInfo().workerInfo(),
          ProcessingStatus.NEW,
          10
        );

        // set Status
        tc.setProcessingStatus(con, ProcessingStatus.DONE, true);
        System.out.println(tc);
    }

    @Test
    public void equalsTest() {
        TileContainer tc1 = new TileContainer();
        TileContainer tc2 = new TileContainer();
        BBox surfaceTileBBox = new BBox(new Vec3d(0, 0, 0), new Vec3d(100, 100, 0));
        BBox intersectionTileBBox = new BBox(new Vec3d(-100, -100, 0), new Vec3d(200, 200, 0));
        BBox dgmTileBBox = new BBox(new Vec3d(-1000, -1000, 0), new Vec3d(1100, 1100, 0));

        tc1.setId(1);
        tc1.setSurfaceTile(new SurfaceTile(surfaceTileBBox));
        tc1.setIntersectionTile(new IntersectionTile(intersectionTileBBox));
        tc1.setDgmTile(new DgmTile(dgmTileBBox));

        tc2.setId(1);
        tc2.setSurfaceTile(new SurfaceTile(surfaceTileBBox));
        tc2.setIntersectionTile(new IntersectionTile(intersectionTileBBox));
        tc2.setDgmTile(new DgmTile(dgmTileBBox));

        Assert.assertTrue(tc2.equals(tc1));

        BBox surfaceTileBBox2 = new BBox(new Vec3d(1, 0, 0), new Vec3d(100, 100, 0));
        tc2.setSurfaceTile(new SurfaceTile(surfaceTileBBox2));
        Assert.assertFalse(tc1.equals(tc2));
    }
}
