package result.aggregation.radiation;

import db.DBController;
import geometry.surface.Surfaces;
import result.AggregationPointResultSet;
import result.aggregation.DefaultResultProcessor;
import result.aggregation.RadiationToDoubleFunction;
import result.genattrib.writer.GenAttribOneLevelWriter;
import result.genattrib.writer.GenAttribTwoLevelWriter;
import util.ErrorHandler;
import util.Timer;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;


public class RadiationSurfaceResultProcessor extends DefaultResultProcessor {

    // private members ----------------------------------------------------------
    private Function<AggregationPointResultSet, Integer> groupBy = AggregationPointResultSet::getThematicId;
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    public RadiationSurfaceResultProcessor(Surfaces surfaces) {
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

        spl.info("Aggregate and write to DB: Generic attributes: surface, radiation...");

        RadiationAggregator radAggregtor = new RadiationAggregator(
          this.getSurfaces());

        try {
            // diffuseRadMonth
            GenAttribTwoLevelWriter writerTwoLevel = new GenAttribTwoLevelWriter(
              "diffuseRad", "Month_", radAggregtor.aggregateRadMonth(groupBy,
              RadiationToDoubleFunction.diffuseRadxArea()));
            writerTwoLevel.write(con);

            // directRadMonth
            writerTwoLevel.setAttributeName("directRad");
            writerTwoLevel.setResultMap(radAggregtor.aggregateRadMonth(groupBy,
              RadiationToDoubleFunction.directRadxArea()));
            writerTwoLevel.write(con);

            // globalRadMonth
            writerTwoLevel.setAttributeName("globalRad");
            writerTwoLevel.setResultMap(radAggregtor.aggregateRadMonth(groupBy,
              RadiationToDoubleFunction.globalRadxArea()));
            writerTwoLevel.write(con);

            // diffuseRadYear
            GenAttribOneLevelWriter writerOneLevel = new GenAttribOneLevelWriter(
              "diffuseRadYear", radAggregtor.aggregateRadYear(groupBy,
              RadiationToDoubleFunction.diffuseRadxArea()));
            writerOneLevel.write(con);

            // directRadYear
            writerOneLevel.setAttributeName("directRadYear");
            writerOneLevel.setResultMap(radAggregtor.aggregateRadYear(groupBy,
              RadiationToDoubleFunction.directRadxArea()));
            writerOneLevel.write(con);

            // globalRadYear
            writerOneLevel.setAttributeName("globalRadYear");
            writerOneLevel.setResultMap(radAggregtor.aggregateRadYear(groupBy,
              RadiationToDoubleFunction.globalRadxArea()));
            writerOneLevel.write(con);

            spl.info(
              "Aggregate and write to DB: Generic attributes: surface, radiation...done!\t"
                + timerAgg.printTimeElapsed());

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
    }
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
