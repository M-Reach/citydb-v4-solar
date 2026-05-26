package tiling;

import cluster.ProcessingStatus;
import com.sun.javafx.geom.Vec2d;
import com.sun.javafx.geom.Vec3d;
import db.*;
import geometry.BBox;
import org.ini4j.Ini;
import org.ini4j.IniPreferences;
import org.junit.*;
import org.junit.runners.MethodSorters;
import util.FilePath;
import util.TestConstants;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.util.prefs.Preferences;

@Ignore("Requires PostgreSQL database")
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TileManagerTest {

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
    public void tileManagerTest() {
        int SRID = 25832;
        double tl = 100;
        double dgml = 1000;

        // Define full extent
        Vec2d ll = new Vec2d(0, 0);
        Vec2d ur = new Vec2d(1000, 1000);

        BBox fullExtent = new BBox(ll, ur);
        TileManager tm = new TileManager(SRID, tl, dgml, fullExtent);
        tm.makeTiles();

        System.out.println(tm.tilingInfo());

        tm.getTiles().get(0).setProcessingStatus(con, ProcessingStatus.DONE, true);
        tm.getTiles().get(99).setProcessingStatus(con, ProcessingStatus.DONE, false);

        for (TileContainer tileContainer : tm.getTiles()) {
            System.out.println(tileContainer);
        }

        System.out.println(tm.tilingInfo());

        // Test if bboxes match
        BBox surfaceTileBBox = new BBox(new Vec3d(0, 0, 0), new Vec3d(100, 100, 0));
        BBox intersectionTileBBox = new BBox(new Vec3d(-100, -100, 0), new Vec3d(200, 200, 0));
        BBox dgmTileBBox = new BBox(new Vec3d(-1000, -1000, 0), new Vec3d(1100, 1100, 0));

        TileContainer tc = tm.getTiles().get(0);

        Assert.assertTrue("BBox calcTile does not match.", tc.getSurfaceTile().getBbox().equals(surfaceTileBBox));
        Assert.assertTrue("BBox intersectionTile does not match.", tc.getIntersectionTile().getBbox().equals(intersectionTileBBox));
        Assert.assertTrue("BBox dgmTile does not match.", tc.getDgmTile().getBbox().equals(dgmTileBBox));
        Assert.assertEquals(tc.getProcessingStatus(), ProcessingStatus.DONE);
    }

    @Test
    public void a_createDbTest() {
        int SRID = 25832;
        DBController.execute(con,
          SQLReader.readSQLFile(FilePath.CREATE_TABLE_tilingbboxes, DBSchemaName.MASTER_SCHEMA_NAME));

        Object[] args = {"tilingbboxes", "surfacegeom", SRID};
        DBController.executePrepared(con,
          SQLReader.readSQLFile(FilePath.UPDATE_COLUMN_SRID, DBSchemaName.MASTER_SCHEMA_NAME), args);

        Object[] args2 = {"tilingbboxes", "intergeom", SRID};
        DBController.executePrepared(con,
          SQLReader.readSQLFile(FilePath.UPDATE_COLUMN_SRID, DBSchemaName.MASTER_SCHEMA_NAME), args2);

        Object[] args4 = {"tilingbboxes", "dgmgeom", SRID};
        DBController.executePrepared(con,
          SQLReader.readSQLFile(FilePath.UPDATE_COLUMN_SRID, DBSchemaName.MASTER_SCHEMA_NAME), args4);
    }

    @Test
    public void b_writeTilesToDBTest() {
        boolean noError = true;

        int SRID = 25832;
        double tl = 100;
        double dgml = 1000;

        // Define full extent
        Vec2d ll = new Vec2d(0, 0);
        Vec2d ur = new Vec2d(1000, 1000);

        BBox fullExtent = new BBox(ll, ur);
        TileManager tm = new TileManager(SRID, tl, dgml, fullExtent);

        tm.makeTiles();
        tm.getTiles().get(3).setProcessingStatus(con, ProcessingStatus.EMPTY, true);
        tm.getTiles().get(4).setProcessingStatus(con, ProcessingStatus.EMPTY, true);
        tm.getTiles().get(5).setProcessingStatus(con, ProcessingStatus.EMPTY, true);
        tm.getTiles().get(6).setProcessingStatus(con, ProcessingStatus.EMPTY, true);
        tm.getTiles().get(7).setProcessingStatus(con, ProcessingStatus.DONE, true);
        tm.getTiles().get(8).setProcessingStatus(con, ProcessingStatus.FAILED, true);
        tm.getTiles().get(9).setProcessingStatus(con, ProcessingStatus.PROCESSING, true);
        tm.writeTilesToDB(con);
    }

    @Test
    public void c_readTilesFromDBTest() {
        TileManager tm = new TileManager();
        tm.readTilesFromDB(con);

        for (TileContainer tileContainer : tm.getTiles()) {
            System.out.println(tileContainer);
        }
    }

    @Test
    public void d_getNextTileTest() {
        TileManager tm = new TileManager();
        TileContainer tc = tm.getNextTile(con);
        System.out.println(tc);
    }

    @Test
    public void e_countTest() {
        TileManager tm = new TileManager();

        int nTiles = tm.nTiles(con);
        int nNextTiles = tm.nNextTiles(con);
        int nEmptyTiles = tm.nEmptyTiles(con);
        boolean hasNextTiles = tm.hasNextTile(con);

        System.out.println("nTiles total: " + nTiles);
        System.out.println("Next tiles: " + nNextTiles);
        System.out.println("Has next tiles: " + hasNextTiles);
        System.out.println("Empty tiles: " + nEmptyTiles);

        Assert.assertEquals(100, nTiles);
        Assert.assertEquals(93, nNextTiles);
        Assert.assertTrue(hasNextTiles);
        Assert.assertEquals(4, nEmptyTiles);
    }

    @Test
    public void d_tilingReportTest() {
        TileManager tm = new TileManager();
        System.out.println(tm.tilingReport(con));
    }
}
