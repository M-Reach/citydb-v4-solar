package result.aggregation.radiation;

import db.DBController;
import geometry.surface.Surfaces;
import result.AggregationPointResultSet;
import result.aggregation.DefaultResultProcessor;
import result.aggregation.RadiationToDoubleFunction;
import result.aggregation.SurfaceTypePredicate;
import result.genattrib.writer.GenAttribOneLevelWriter;
import result.genattrib.writer.GenAttribTwoLevelWriter;
import util.ErrorHandler;
import util.Timer;
import util.log.SunPotLogger;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;


public class RadiationBuildingResultProcessor extends DefaultResultProcessor {

    // private members ----------------------------------------------------------
    private Function<AggregationPointResultSet, Integer> groupBy = AggregationPointResultSet::getBuidingRootId;
    private SunPotLogger spl = SunPotLogger.getInstance();

    // constructor --------------------------------------------------------------
    public RadiationBuildingResultProcessor(Surfaces surfaces) {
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
          "Aggregate and write to DB: Generic attributes: building, radiation...");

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

            // diffuseRadWallsMonth
            writerTwoLevel.setAttributeName("diffuseRadWalls");
            writerTwoLevel.setResultMap(
              radAggregtor.aggregateRadMonth(SurfaceTypePredicate.isWallSurface(),
                groupBy, RadiationToDoubleFunction.diffuseRadxArea()));
            writerTwoLevel.write(con);

            // directRadWallsMonth
            writerTwoLevel.setAttributeName("directRadWalls");
            writerTwoLevel.setResultMap(
              radAggregtor.aggregateRadMonth(SurfaceTypePredicate.isWallSurface(),
                groupBy, RadiationToDoubleFunction.directRadxArea()));
            writerTwoLevel.write(con);

            // glboalRadWallsMonth
            writerTwoLevel.setAttributeName("globalRadWalls");
            writerTwoLevel.setResultMap(
              radAggregtor.aggregateRadMonth(SurfaceTypePredicate.isWallSurface(),
                groupBy, RadiationToDoubleFunction.globalRadxArea()));
            writerTwoLevel.write(con);

            // diffuseRadWallsYear
            writerOneLevel.setAttributeName("diffuseRadWallsYear");
            writerOneLevel.setResultMap(
              radAggregtor.aggregateRadYear(SurfaceTypePredicate.isWallSurface(),
                groupBy, RadiationToDoubleFunction.diffuseRadxArea()));
            writerOneLevel.write(con);

            // directRadWallsYear
            writerOneLevel.setAttributeName("directRadWallsYear");
            writerOneLevel.setResultMap(
              radAggregtor.aggregateRadYear(SurfaceTypePredicate.isWallSurface(),
                groupBy, RadiationToDoubleFunction.directRadxArea()));
            writerOneLevel.write(con);

            // glboalRadWallsYear
            writerOneLevel.setAttributeName("globalRadWallsYear");
            writerOneLevel.setResultMap(
              radAggregtor.aggregateRadYear(SurfaceTypePredicate.isWallSurface(),
                groupBy, RadiationToDoubleFunction.globalRadxArea()));
            writerOneLevel.write(con);

            // diffuseRadRoofsMonth
            writerTwoLevel.setAttributeName("diffuseRadRoofs");
            writerTwoLevel.setResultMap(
              radAggregtor.aggregateRadMonth(SurfaceTypePredicate.isRoofSurface(),
                groupBy, RadiationToDoubleFunction.diffuseRadxArea()));
            writerTwoLevel.write(con);

            // directRadRoofsMonth
            writerTwoLevel.setAttributeName("directRadRoofs");
            writerTwoLevel.setResultMap(
              radAggregtor.aggregateRadMonth(SurfaceTypePredicate.isRoofSurface(),
                groupBy, RadiationToDoubleFunction.directRadxArea()));
            writerTwoLevel.write(con);

            // glboalRadRoofsMonth
            writerTwoLevel.setAttributeName("globalRadRoofs");
            writerTwoLevel.setResultMap(
              radAggregtor.aggregateRadMonth(SurfaceTypePredicate.isRoofSurface(),
                groupBy, RadiationToDoubleFunction.globalRadxArea()));
            writerTwoLevel.write(con);

            // diffuseRadRoofsYear
            writerOneLevel.setAttributeName("diffuseRadRoofsYear");
            writerOneLevel.setResultMap(
              radAggregtor.aggregateRadYear(SurfaceTypePredicate.isRoofSurface(),
                groupBy, RadiationToDoubleFunction.diffuseRadxArea()));
            writerOneLevel.write(con);

            // directRadRoofsYear
            writerOneLevel.setAttributeName("directRadRoofsYear");
            writerOneLevel.setResultMap(
              radAggregtor.aggregateRadYear(SurfaceTypePredicate.isRoofSurface(),
                groupBy, RadiationToDoubleFunction.directRadxArea()));
            writerOneLevel.write(con);

            // glboalRadRoofsYear
            writerOneLevel.setAttributeName("globalRadRoofsYear");
            writerOneLevel.setResultMap(
              radAggregtor.aggregateRadYear(SurfaceTypePredicate.isRoofSurface(),
                groupBy, RadiationToDoubleFunction.globalRadxArea()));
            writerOneLevel.write(con);

            spl.info(
              "Aggregate and write to DB: Generic attributes: building, radiation...done!\t"
                + timerAgg.printTimeElapsed());

        } catch (SQLException e) {
            ErrorHandler.handleSQLExeption(e);
        }
    }
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
