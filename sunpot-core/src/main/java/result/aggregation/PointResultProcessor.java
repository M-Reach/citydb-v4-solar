package result.aggregation;

import db.DBController;
import db.DBSchemaName;
import db.SQLReader;
import geometry.point.SurfacePoint;
import geometry.surface.Surface;
import geometry.surface.Surfaces;
import org.postgresql.copy.CopyIn;
import org.postgresql.copy.CopyManager;
import org.postgresql.core.BaseConnection;
import util.ErrorHandler;
import util.FilePath;
import util.Timer;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.SQLException;


public class PointResultProcessor implements ResultProcessor {

    // private members ----------------------------------------------------------
    private Surfaces surfaces;
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    public PointResultProcessor() {
    }

    public PointResultProcessor(Surfaces surfaces) {
        super();
        this.surfaces = surfaces;
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------

    /**
     * Aggregates the results per point on surface and building level. Further,
     * results for points are written to table <code>results_points</code> and
     * results for surfaces and buildings are written as generic attributes.
     */
    @Override
    public void aggregateAndWriteToDB() {

        Connection con = DBController.getConnection();

        // point results
        Timer timerWriteDBPoints = Timer.getInstance();

        spl.info("Writing Point results to DB ...");

        writeResultsToDBPoints(con);

        spl.info("Writing Point results to DB ..."
          + timerWriteDBPoints.printTimeElapsed());

        DBController.close(con);
    }

    /**
     * Aggregates the results per point on surface and building level. Further,
     * results for points are written to table <code>results_points</code> and
     * results for surfaces and buildings are written as generic attributes.
     */
    @Override
    public void aggregateAndWriteToDB(Connection con) {
        // point results
        Timer timerWriteDBPoints = Timer.getInstance();

        spl.info("Writing Point results to DB ...");

        writeResultsToDBPoints(con);

        spl.info("Writing Point results to DB ..."
          + timerWriteDBPoints.printTimeElapsed());

    }

    // private methods ----------------------------------------------------------

    /**
     * Write SunpotentialResultSet for each Point to DB
     */
    void writeResultsToDBPoints(Connection con) {

        String delimiter = ";";
        con = DBController.getConnection();

        try {
            if (con.getAutoCommit())
                con.setAutoCommit(false);

            CopyManager cm = new CopyManager((BaseConnection) con);
            CopyIn cin = cm.copyIn(
              "COPY " + DBSchemaName.MASTER_SCHEMA_NAME + ".results_points(id,surfacetype,surface_id,thematic_id,building_id,month,area_surface,"
                + "area_point,directrad,diffuserad,globalrad,svf,diffuseamount,imax,jmax) FROM STDIN WITH DELIMITER '"
                + delimiter + "'");

            // for all surfaces
            for (Surface surface : surfaces.getSurfaces()) {
                // for all points of a surface
                for (SurfacePoint surfacePoint : surface.getPoints()) {
                    for (int month = 1; month <= 12; month++) {

                        StringBuilder stb = new StringBuilder();

                        stb.append(surfacePoint.getId());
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
                        stb.append(
                          surfacePoint.getResultSet().diffuseAmountMonth(month));
                        stb.append(delimiter);
                        stb.append(surfacePoint.getImax());
                        stb.append(delimiter);
                        stb.append(surfacePoint.getJmax());
                        stb.append("\n");

                        byte[] bytes_stb = stb.toString().getBytes();
                        cin.writeToCopy(bytes_stb, 0, bytes_stb.length);
                    }
                }
            }

            cin.endCopy();
            con.commit();

            // Join points to results table
            DBController.executeUpdate(con,
              SQLReader.readSQLFile(FilePath.ADD_GEOM_results_points.getPath(), DBSchemaName.MASTER_SCHEMA_NAME));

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
