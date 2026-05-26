package intersection;

import config.ShadowingFeature;
import config.ShadowingFeatureType;
import db.DBController;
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

@Ignore("Requires PostgreSQL database")
public class IntersectionGeometriesTest_TIN {

    // private members ----------------------------------------------------------
    private static Connection con;

    // Setup --------------------------------------------------------------------
    @BeforeClass
    public static void dbSetup() {

        String host = "10.162.246.160";
        String dbname = "citydb";
        String username = "postgres";
        String pwd = "postgres";
        int port = 1002;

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
    public void readIntersectionGeometries_Tin() {

        boolean condition = false;
        IntersectionGeometries ingeo = null;
        Point llb = new Point(4460000, 5330000);
        Point urt = new Point(4470000, 5340000);
        llb.setSrid(31468);
        urt.setSrid(31468);


        PGbox2d pgbbox = new PGbox2d(llb, urt);
        BBox bbox = new BBox(pgbbox);

        ShadowingFeature sf = new ShadowingFeature(ShadowingFeatureType.TIN);
        sf.addGMLID("relief_01");
        sf.addGMLID("relief_05");
        sf.addGMLID("relief_20");

        TileContainer tc = new TileContainer();
        tc.setSurfaceTile(new SurfaceTile(bbox));
        tc.setIntersectionTile(new IntersectionTile(bbox));

        try {
            ingeo = new IntersectionGeometries(tc);
            ingeo.readIntersectionGeometries(con, sf);
            ingeo.writeTriangles(con);

            condition = true;
        } catch (Exception e) {
            e.printStackTrace();
        }

        // TODO add assertions

        // count surfaces from db (tin + buildings)
        // String sql = "SELECT COUNT(*) FROM citydb.tin_relief tr INNER JOIN
        // citydb.surface_geometry sg ON tr.surface_geometry_id = sg.root_id where
        // sg.parent_id IS NOT NULL AND sg.id in (select centroid.id from (SELECT
        // sg.id, ST_Centroid(ST_Extent(sg.geometry)) as center FROM
        // citydb.tin_relief tr INNER JOIN citydb.surface_geometry sg ON
        // tr.surface_geometry_id = sg.root_id WHERE sg.parent_id IS NOT NULL AND
        // tr.id = 2 GROUP by sg.id) as centroid where centroid.center &&
        // ST_MakeBox2D(ST_Point(4469500, 5333000), ST_Point(4470000, 5333500)));";
        // String sql2 = "SELECT COUNT(*) FROM citydb.thematic_surface ts INNER JOIN
        // citydb.surface_geometry sg ON ts.lod2_multi_surface_id = sg.root_id where
        // sg.parent_id IS NOT NULL AND ts.objectclass_id != 35 AND ts.building_id
        // in (select centroid.building_id from (SELECT ts.building_id,
        // ST_Centroid(ST_Extent(sg.geometry)) as center FROM
        // citydb.thematic_surface ts INNER JOIN citydb.surface_geometry sg ON
        // ts.lod2_multi_surface_id = sg.root_id WHERE sg.parent_id IS NOT NULL AND
        // ts.objectclass_id = 35 GROUP by ts.building_id) as centroid where
        // centroid.center && ST_MakeBox2D(ST_Point(4469500, 5333000),
        // ST_Point(4470000, 5333500)));";
        // int db_surfaces = DBController.count( con, sql );
        // int db_surfaces2 = DBController.count( con, sql2 );
        //
        // // count surfaces
        // HashSet<Integer> set = new HashSet<Integer>();
        // for ( Triangle tr : ingeo.getTriangles() ) {
        // System.out.println( tr.toString() );
        // set.add( tr.getSurface_id() );
        // }

        // System.out.println( "Surfaces\t" + set.size() );
        // System.out.println( "Triangles\t" + ingeo.getTriangles().size() );
        //
        // // all surfaces triangulated?
        // Assert.assertEquals( db_surfaces + db_surfaces2, set.size() );
        // no exception raised?
        Assert.assertTrue(condition);

    }
}
