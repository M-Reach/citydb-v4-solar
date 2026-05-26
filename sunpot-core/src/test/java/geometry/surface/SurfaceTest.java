package geometry.surface;

import db.DBController;
import db.DBSchemaName;
import db.TestConnection;
import db.TestConnectionSetup;
import geometry.point.SurfacePoint;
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
public class SurfaceTest {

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
    public void makeSurfacesTest() {

    }

    @SuppressWarnings("deprecation")
    @Test
    public void readSurfacesTest() {
        boolean condition = false;
        Surfaces surfaces = null;

        try {
            surfaces = new Surfaces();
            surfaces.readSurfaces(con, true, true);

            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        // count wall points
        int cnt_wallpoints = DBController.countRows(con, DBSchemaName.MASTER_SCHEMA_NAME, "wallpoint");

        // count roof points
        int cnt_roofpoints = DBController.countRows(con, DBSchemaName.MASTER_SCHEMA_NAME, "roofpoint");

        // count walls
        int walls = DBController.count(con,
          "select count(distinct surface_id) from " + DBSchemaName.MASTER_SCHEMA_NAME + ".wallpoint;");

        // count roofs
        int roofs = DBController.count(con,
          "select count(distinct surface_id) from " + DBSchemaName.MASTER_SCHEMA_NAME + ".roofpoint;");

        int cntwalls = 0;
        int cntroofs = 0;
        int cntwallpoints = 0;
        int cntroofpoints = 0;

        // count wall and roofpoints
        for (Surface s : surfaces.getSurfaces()) {
            if (s.getSurfaceType() == SurfaceType.WallSurface) {
                cntwalls++;
                for (SurfacePoint sp : s.getPoints()) {
                    if (sp != null)
                        cntwallpoints++;
                }
                continue;
            }

            if (s.getSurfaceType() == SurfaceType.RoofSurface) {
                cntroofs++;
                for (SurfacePoint sp : s.getPoints()) {
                    if (sp != null)
                        cntroofpoints++;
                }
                continue;
            }
        }

        surfaces.getSurfaces().parallelStream()
          .filter(surf -> surf.getThematicId() == 184)
          .forEach(surf -> System.out.println(surf));

        surfaces.getSurfaces().parallelStream()
          .filter(surf -> surf.getThematicId() == 12)
          .forEach(surf -> System.out.println(surf));

        // No exception?
        Assert.assertTrue(condition);

        // all wall and roofs created?
        Assert.assertEquals(walls + roofs, cntwalls + cntroofs, 0);

        // all wall- and roofpoints created?
        Assert.assertEquals(cnt_roofpoints + cnt_wallpoints,
          cntwallpoints + cntroofpoints, 0);

        System.out.println();
    }
}
