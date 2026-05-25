package result.aggregation.svf;

import db.DBController;
import geometry.surface.Surfaces;
import result.AggregationPointResultSet;
import result.aggregation.DefaultResultProcessor;
import result.genattrib.writer.GenAttribSVFWriter;
import util.ErrorHandler;
import util.Timer;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;


public class SVFSurfaceResultProcessor extends DefaultResultProcessor {
    // private members ----------------------------------------------------------
    private Function<AggregationPointResultSet, Integer> groupBy = AggregationPointResultSet::getThematicId;
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    public SVFSurfaceResultProcessor(Surfaces surfaces) {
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
          "Aggregate and write to DB: Generic attributes: surface, svf...");

        SVFAggregator svfAggregator = new SVFAggregator(getSurfaces());

        GenAttribSVFWriter genAttribWriter = new GenAttribSVFWriter("SVF",
          svfAggregator.aggregatePerSurface(groupBy));

        spl.info(
          "Aggregate and write to DB: Generic attributes: surface, svf...done!\t"
            + timerAgg.printTimeElapsed());

        try {
            genAttribWriter.write(con);
        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
    }
}
