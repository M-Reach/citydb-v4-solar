
package result.aggregation;

import db.DBController;
import db.DBSchemaName;
import geometry.point.SurfacePoint;
import geometry.surface.Surface;
import geometry.surface.Surfaces;
import org.postgresql.copy.CopyIn;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import util.ErrorHandler;
import util.Timer;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.SQLException;


public class PointResultProcessorTexture implements ResultProcessor {

    private Surfaces surfaces;
    private SunPotLogger spl = SunPotLogger.getInstance();

    public PointResultProcessorTexture() {
    }

    public PointResultProcessorTexture(Surfaces surfaces) {
        super();
        this.surfaces = surfaces;
    }

    @Override
    public void aggregateAndWriteToDB() {

        Connection con = DBController.getConnection();

        Timer timerWriteDBPoints = Timer.getInstance();
        spl.info("Writing Point (for texture) results to DB ...");

        writeResultsToDBPoints(con);

        spl.info("Writing Point (for texture) results to DB ...done!\t"
          + timerWriteDBPoints.printTimeElapsed());

        DBController.close(con);
    }

    @Override
    public void aggregateAndWriteToDB(Connection con) {
        // point results
        Timer timerWriteDBPoints = Timer.getInstance();
        spl.info("Writing Point (for texture) results to DB ...");

        writeResultsToDBPoints(con);

        spl.info("Writing Point (for texture) results to DB ...done!\t"
          + timerWriteDBPoints.printTimeElapsed());
    }

    void writeResultsToDBPoints(Connection con) {

        String delimiter = ";";
        con = DBController.getConnection();

        try {
            if (con.getAutoCommit())
                con.setAutoCommit(false);

            CopyManager cm = new CopyManager((BaseConnection) con);
            CopyIn cin = cm.copyIn(
              "COPY " + DBSchemaName.MASTER_SCHEMA_NAME + ".results_points(id,i,j,imax,jmax,surfacetype,surface_id," +
                "thematic_id,building_id,month,area_surface,area_point,directrad,diffuserad,globalrad,svf,diffuseamount,x,y,z,tex_coords_wkt) " +
                "FROM STDIN WITH DELIMITER '" + delimiter + "'");

            for (Surface surface : surfaces.getSurfaces()) {
                for (SurfacePoint surfacePoint : surface.getPoints()) {
                    for (int month = 1; month <= 12; month++) {

                        StringBuilder stb = new StringBuilder();

                        stb.append(surfacePoint.getId());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getI());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getJ());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getImax());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getJmax());
                        stb.append(delimiter);
                        stb.append(surface.getSurfaceType());
                        stb.append(delimiter);
                        stb.append(surface.getId());
                        stb.append(delimiter);
                        stb.append(surface.getThematicId());
                        stb.append(delimiter);
                        stb.append(surface.getBuildingRootId());
                        stb.append(delimiter);
                        stb.append(month);
                        stb.append(delimiter);
                        stb.append(surface.getArea());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getArea());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getResultSet().directRadMonth(month));
                        stb.append(delimiter);
                        stb.append(surfacePoint.getResultSet().diffuseRadMonth(month));
                        stb.append(delimiter);
                        stb.append(surfacePoint.getResultSet().globalRadMonth(month));
                        stb.append(delimiter);
                        stb.append(surfacePoint.getResultSet().getSkyViewFactor());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getResultSet().diffuseAmountMonth(month));
                        stb.append(delimiter);
                        stb.append(surfacePoint.getX());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getY());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getZ());
                        stb.append(delimiter);
                        stb.append(surface.getTextureCoordinatesWKT());
                        stb.append("\n");

                        byte[] bytes_stb = stb.toString().getBytes();
                        cin.writeToCopy(bytes_stb, 0, bytes_stb.length);
                    }
                }
            }

            cin.endCopy();
            con.commit();

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
    }

    // getter -------------------------------------------------------------------
    public Surfaces getSurfaces() {
        return surfaces;
    }

    // setter -------------------------------------------------------------------
    public void setSurfaces(Surfaces surfaces) {
        this.surfaces = surfaces;
    }
}
