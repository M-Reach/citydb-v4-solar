package intersection;

import com.sun.javafx.geom.Vec3d;
import config.ShadowingFeature;
import config.ShadowingFeatureType;
import config.SunpotConfig;
import db.DBController;
import db.DBSchemaName;
import db.TestConnection;
import db.TestConnectionSetup;
import geometry.BBox;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.postgis.PGbox2d;
import org.postgis.Point;
import tiling.IntersectionTile;
import tiling.SurfaceTile;
import tiling.TileContainer;

import java.sql.Connection;
import java.util.ArrayList;


@Ignore("Requires PostgreSQL database")
public class IntersectionGeometriesTest {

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
    public void readIntersectionGeometriesTest() {

        boolean condition = false;
        IntersectionGeometries ingeo = null;

        Point llb = new Point(4460000, 5330000);
        Point urt = new Point(4470000, 5340000);
        llb.setSrid(31468);
        urt.setSrid(31468);

        PGbox2d pgbbox = new PGbox2d(llb, urt);
        BBox bBox = new BBox(pgbbox);

        TileContainer tc = new TileContainer();
        tc.setIntersectionTile(new IntersectionTile(bBox));
        tc.setSurfaceTile(new SurfaceTile(bBox));

        try {
            ingeo = new IntersectionGeometries(tc);
            ShadowingFeature sf = new ShadowingFeature(
              ShadowingFeatureType.LoD2WallRoof);
            ingeo.readIntersectionGeometries(con, sf);
            ingeo.writeTriangles(con);

            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        // all surfaces triangulated?
//    Assert.assertEquals(229, ingeo.getTriangles().size(), 0);
        // no exception raised?
        Assert.assertTrue(condition);
        System.out.println();
    }

    @Test
    public void writeTrianglesTest() {
        Point llb = new Point(4460000, 5330000);
        Point urt = new Point(4470000, 5340000);
        llb.setSrid(31468);
        urt.setSrid(31468);
        PGbox2d pgbbox = new PGbox2d(llb, urt);
        BBox bBox = new BBox(pgbbox);

        TileContainer tc = new TileContainer();
        tc.setIntersectionTile(new IntersectionTile(bBox));
        tc.setSurfaceTile(new SurfaceTile(bBox));

        SunpotConfig sp = new SunpotConfig();
        sp.setSRID(3301);
        IntersectionGeometries ig = new IntersectionGeometries(sp, tc);

        String createTable = "DROP TABLE IF EXISTS " + DBSchemaName.MASTER_SCHEMA_NAME + ".triangles; "
          + "CREATE TABLE " + DBSchemaName.MASTER_SCHEMA_NAME + ".triangles (id  SERIAL PRIMARY KEY, surface_id integer, tile_id integer, bin bytea, geom geometry(polygonz,"
          + sp.getSRID() + "));";
        DBController.executeUpdate(con, createTable);

        String sqlCreateIndex = "CREATE UNIQUE INDEX triangles_binary on " + DBSchemaName.MASTER_SCHEMA_NAME + ".triangles(bin);";
        DBController.executeUpdate(con, sqlCreateIndex);

        Vec3d v0 = new Vec3d(0, 0, 0);
        Vec3d v1 = new Vec3d(1, 0, 0);
        Vec3d v2 = new Vec3d(1, 1, 0);
        Vec3d v4 = new Vec3d(-1, 1, 0);

        ArrayList<Triangle> list = new ArrayList<>();

        Triangle tr0 = new Triangle(1, v0, v1, v2);
        list.add(tr0);
        list.add(tr0);
        Triangle tr1 = new Triangle(1, v4, v1, v2);
        list.add(tr1);

//    ig.setTriangles(list);
        ig.writeTriangles(con);

    }
}
