package result.aggregation.svf;

import db.DBController;
import geometry.surface.Surfaces;
import result.AggregationPointResultSet;
import result.aggregation.DefaultResultProcessor;
import result.aggregation.SurfaceTypePredicate;
import result.genattrib.writer.GenAttribSVFWriter;
import util.ErrorHandler;
import util.Timer;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;


public class SVFBuildingResultProcessor extends DefaultResultProcessor {
    // private members ----------------------------------------------------------
    private Function<AggregationPointResultSet, Integer> groupBy = AggregationPointResultSet::getBuidingRootId;
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------

    public SVFBuildingResultProcessor(Surfaces surfaces) {
        super(surfaces);
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    /*
     * (non-Javadoc)
     * @see result.aggregation.DefaultResultProcessor#aggregateAndWriteToDB()
     */
    @Override
    public void aggregateAndWriteToDB() {
        Connection con = DBController.getConnection();
        aggregateAndWriteToDB(con);
        DBController.close(con);
    }

    /*
     * (non-Javadoc)
     * @see
     * result.aggregation.DefaultResultProcessor#aggregateAndWriteToDB(java.sql.
     * Connection)
     */
    @Override
    public void aggregateAndWriteToDB(Connection con) {

        Timer timerAgg = Timer.getInstance();
        spl.info(
          "Aggregate and write to DB: Generic attributes: building, svf...");

        SVFAggregator svfAggregator = new SVFAggregator(getSurfaces());

        try {
            GenAttribSVFWriter genAttribWriter = new GenAttribSVFWriter("SVF",
              svfAggregator.aggregatePerSurface(groupBy));
            genAttribWriter.write(con);

            genAttribWriter.setAttributeName("SVFRoofs");
            genAttribWriter.setResultMap(svfAggregator.aggregatePerSurface(
              SurfaceTypePredicate.isRoofSurface(), groupBy));
            genAttribWriter.write(con);

            genAttribWriter.setAttributeName("SVFWalls");
            genAttribWriter.setResultMap(svfAggregator.aggregatePerSurface(
              SurfaceTypePredicate.isWallSurface(), groupBy));
            genAttribWriter.write(con);

            spl.info(
              "Aggregate and write to DB: Generic attributes: building, svf...done!\t"
                + timerAgg.printTimeElapsed());

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
    }
}
