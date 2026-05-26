package results.aggregation;

import db.DBController;
import db.TestConnection;
import db.TestConnectionSetup;
import geometry.point.SurfacePoint;
import geometry.surface.Surface;
import geometry.surface.SurfaceType;
import geometry.surface.Surfaces;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import result.SunPotPointResultSet;
import result.aggregation.ResultProcessorContext;
import result.aggregation.radiation.RadiationBuildingResultProcessor;
import result.aggregation.radiation.RadiationSurfaceResultProcessor;
import result.aggregation.svf.SVFBuildingResultProcessor;
import result.aggregation.svf.SVFSurfaceResultProcessor;

import java.sql.Connection;


@Ignore("Requires PostgreSQL database")
public class AggregationTest {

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

    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------

    @Test
    public void multiSurfaceAggregationTest() {

        // Create Surfaces
        // new Surface( id, thematicId, buildingId, surfaceType, azimut, zenit, area
        // )

        // @formatter:off
        // RoofSurfaces
        Surface surf_01 = new Surface(1, 6, 10, SurfaceType.RoofSurface, 0, 0, 6 * 2);
        Surface surf_02 = new Surface(2, 7, 10, SurfaceType.RoofSurface, 0, 0, 2 * 2);
        Surface surf_03 = new Surface(3, 7, 10, SurfaceType.RoofSurface, 0, 0, 2 * 2);
        Surface surf_04 = new Surface(4, 7, 10, SurfaceType.RoofSurface, 0, 0, 2 * 2);

        // WallSurfaces
        // front
        Surface surf_05 = new Surface(5, 2, 10, SurfaceType.WallSurface, 0, 0, 3 * 1);
        Surface surf_06 = new Surface(6, 2, 10, SurfaceType.WallSurface, 0, 0, 3 * 1);
        Surface surf_07 = new Surface(7, 2, 10, SurfaceType.WallSurface, 0, 0, 3 * 1);
        Surface surf_08 = new Surface(8, 2, 10, SurfaceType.WallSurface, 0, 0, 3 * 1);
        Surface surf_10 = new Surface(10, 1, 10, SurfaceType.WallSurface, 0, 0, 2 * 6);
        // right
        Surface surf_09 = new Surface(9, 3, 10, SurfaceType.WallSurface, 0, 0, 6 * 6);
        // left
        Surface surf_11 = new Surface(11, 4, 10, SurfaceType.WallSurface, 0, 0, 6 * 6);
        // back
        Surface surf_12 = new Surface(12, 5, 10, SurfaceType.WallSurface, 0, 0, 4 * 6);

        // @formatter:on

        // Create PointResultSet
        SunPotPointResultSet pointResultSet = new SunPotPointResultSet();
        for (int i = 1; i <= 6; i++) {
            pointResultSet.setDiffuseRad(i, i);
            pointResultSet.setDirectRad(i, i * 2);
        }

        int val = 6;
        for (int i = 7; i <= 12; i++) {
            pointResultSet.setDiffuseRad(i, val);
            pointResultSet.setDirectRad(i, val * 2);
            val--;
        }

        // Create surface points
        // roof 1
        SurfacePoint surfacePoint01 = new SurfacePoint(1, 1, 1, 1, 3,
          pointResultSet.clone());
        surfacePoint01.getResultSet().setSkyViewFactor(0.1);
        SurfacePoint surfacePoint02 = new SurfacePoint(2, 1, 1, 1, 3,
          pointResultSet.clone());
        surfacePoint02.getResultSet().setSkyViewFactor(0.2);
        SurfacePoint surfacePoint03 = new SurfacePoint(3, 1, 1, 1, 3,
          pointResultSet.clone());
        surfacePoint03.getResultSet().setSkyViewFactor(0.3);
        SurfacePoint surfacePoint04 = new SurfacePoint(4, 1, 1, 1, 3,
          pointResultSet.clone());
        surfacePoint04.getResultSet().setSkyViewFactor(0.4);

        surf_01.getPoints().add(surfacePoint01);
        surf_01.getPoints().add(surfacePoint02);
        surf_01.getPoints().add(surfacePoint03);
        surf_01.getPoints().add(surfacePoint04);

        // roof 2
        SurfacePoint surfacePoint05 = new SurfacePoint(5, 1, 1, 1, 4,
          pointResultSet.clone());
        surfacePoint05.getResultSet().setSkyViewFactor(0.45);
        surf_02.getPoints().add(surfacePoint05);

        // roof 3
        SurfacePoint surfacePoint06 = new SurfacePoint(6, 1, 1, 1, 4,
          pointResultSet.clone());
        surfacePoint06.getResultSet().setSkyViewFactor(0.4);
        surf_03.getPoints().add(surfacePoint06);

        // roof 4
        SurfacePoint surfacePoint07 = new SurfacePoint(7, 1, 1, 1, 2,
          pointResultSet.clone());
        surfacePoint07.getResultSet().setSkyViewFactor(0.3);
        SurfacePoint surfacePoint08 = new SurfacePoint(8, 1, 1, 1, 2,
          pointResultSet.clone());
        surfacePoint08.getResultSet().setSkyViewFactor(0.1);

        surf_04.getPoints().add(surfacePoint07);
        surf_04.getPoints().add(surfacePoint08);

        // wall 5
        SurfacePoint surfacePoint09 = new SurfacePoint(9, 1, 1, 1, 1,
          pointResultSet.clone());
        surfacePoint09.getResultSet().setSkyViewFactor(0.9);
        SurfacePoint surfacePoint10 = new SurfacePoint(10, 1, 1, 1, 1,
          pointResultSet.clone());
        surfacePoint10.getResultSet().setSkyViewFactor(0.2);
        SurfacePoint surfacePoint11 = new SurfacePoint(11, 1, 1, 1, 1,
          pointResultSet.clone());
        surfacePoint11.getResultSet().setSkyViewFactor(0.1);

        surf_05.getPoints().add(surfacePoint09);
        surf_05.getPoints().add(surfacePoint10);
        surf_05.getPoints().add(surfacePoint11);

        // wall 6
        SurfacePoint surfacePoint12 = new SurfacePoint(12, 1, 1, 1, 1.5,
          pointResultSet.clone());
        surfacePoint12.getResultSet().setSkyViewFactor(0.5);
        SurfacePoint surfacePoint13 = new SurfacePoint(13, 1, 1, 1, 1.5,
          pointResultSet.clone());
        surfacePoint13.getResultSet().setSkyViewFactor(0.5);

        surf_06.getPoints().add(surfacePoint12);
        surf_06.getPoints().add(surfacePoint13);

        // wall 7
        SurfacePoint surfacePoint15 = new SurfacePoint(15, 1, 1, 1, 3,
          pointResultSet.clone());
        surfacePoint15.getResultSet().setSkyViewFactor(0.1);
        surf_07.getPoints().add(surfacePoint15);

        // wall 8
        SurfacePoint surfacePoint14 = new SurfacePoint(14, 1, 1, 1, 3,
          pointResultSet.clone());
        surfacePoint14.getResultSet().setSkyViewFactor(0.0);
        surf_08.getPoints().add(surfacePoint14);

        // wall 9
        SurfacePoint surfacePoint16 = new SurfacePoint(16, 1, 1, 1, 6,
          pointResultSet.clone());
        surfacePoint16.getResultSet().setSkyViewFactor(0.1);
        SurfacePoint surfacePoint17 = new SurfacePoint(17, 1, 1, 1, 6,
          pointResultSet.clone());
        surfacePoint17.getResultSet().setSkyViewFactor(0.9);
        SurfacePoint surfacePoint18 = new SurfacePoint(18, 1, 1, 1, 6,
          pointResultSet.clone());
        surfacePoint18.getResultSet().setSkyViewFactor(0.0);
        SurfacePoint surfacePoint19 = new SurfacePoint(19, 1, 1, 1, 6,
          pointResultSet.clone());
        surfacePoint19.getResultSet().setSkyViewFactor(0.0);
        SurfacePoint surfacePoint20 = new SurfacePoint(20, 1, 1, 1, 6,
          pointResultSet.clone());
        surfacePoint20.getResultSet().setSkyViewFactor(0.6);
        SurfacePoint surfacePoint21 = new SurfacePoint(21, 1, 1, 1, 6,
          pointResultSet.clone());
        surfacePoint21.getResultSet().setSkyViewFactor(0.8);

        surf_09.getPoints().add(surfacePoint16);
        surf_09.getPoints().add(surfacePoint17);
        surf_09.getPoints().add(surfacePoint18);
        surf_09.getPoints().add(surfacePoint19);
        surf_09.getPoints().add(surfacePoint20);
        surf_09.getPoints().add(surfacePoint21);

        // wall 10
        SurfacePoint surfacePoint22 = new SurfacePoint(22, 1, 1, 1, 12,
          pointResultSet.clone());
        surfacePoint22.getResultSet().setSkyViewFactor(0.0);

        for (int i = 1; i <= 12; i++) {
            surfacePoint22.getResultSet().setDiffuseRad(i, 0);
            surfacePoint22.getResultSet().setDirectRad(i, 0);
        }

        surf_10.getPoints().add(surfacePoint22);

        // wall 11
        SurfacePoint surfacePoint23 = new SurfacePoint(23, 1, 1, 1, 36,
          pointResultSet.clone());
        surfacePoint23.getResultSet().setSkyViewFactor(0.1);

        surf_11.getPoints().add(surfacePoint23);

        // wall 12
        SurfacePoint surfacePoint24 = new SurfacePoint(24, 1, 1, 1, 24,
          pointResultSet.clone());
        surfacePoint24.getResultSet().setSkyViewFactor(0.1);

        surf_12.getPoints().add(surfacePoint24);

        // Create Surfaces
        Surfaces surfaces = new Surfaces();
        surfaces.getSurfaces().add(surf_01);
        surfaces.getSurfaces().add(surf_02);
        surfaces.getSurfaces().add(surf_03);
        surfaces.getSurfaces().add(surf_04);
        surfaces.getSurfaces().add(surf_05);
        surfaces.getSurfaces().add(surf_06);
        surfaces.getSurfaces().add(surf_07);
        surfaces.getSurfaces().add(surf_08);
        surfaces.getSurfaces().add(surf_09);
        surfaces.getSurfaces().add(surf_10);
        surfaces.getSurfaces().add(surf_11);
        surfaces.getSurfaces().add(surf_12);

        for (Surface surf : surfaces.getSurfaces()) {
            System.out.printf("%d\t%d\t%d\t%s\t%2.2f\n", surf.getId(),
              surf.getThematicId(), surf.getBuildingRootId(), surf.getSurfaceType(),
              surf.getArea());
            for (SurfacePoint pt : surf.getPoints()) {
                System.out.printf("\t\t%d\t%2.2f\t%2.2f\n", pt.getId(), pt.getArea(),
                  pt.getResultSet().diffuseRadMonth(1));
            }
        }

        ResultProcessorContext context = new ResultProcessorContext();

        // surfaces
        RadiationSurfaceResultProcessor surfaceResultProcessor = new RadiationSurfaceResultProcessor(
          surfaces);
        context.add(surfaceResultProcessor);

        SVFSurfaceResultProcessor svfResultProcessor = new SVFSurfaceResultProcessor(
          surfaces);
        context.add(svfResultProcessor);

        // buildings
        RadiationBuildingResultProcessor buildingradResultProcessor = new RadiationBuildingResultProcessor(
          surfaces);
        context.add(buildingradResultProcessor);

        SVFBuildingResultProcessor svfBuildingResultProcessor = new SVFBuildingResultProcessor(
          surfaces);
        context.add(svfBuildingResultProcessor);

        context.run();

        // TODO Add assertions for all attributes!

    }
}
