package result.aggregation.radiation;

import geometry.surface.Surface;
import geometry.surface.Surfaces;
import result.AggregationPointResultSet;
import result.AggregationPointResultSetRadiation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;


public class RadiationAggregator {
    // private members ----------------------------------------------------------
    private List<AggregationPointResultSetRadiation> aggregationPointList = Collections
      .synchronizedList(new ArrayList<AggregationPointResultSetRadiation>());

    // constructor --------------------------------------------------------------
    public RadiationAggregator(Surfaces surfaces) {
        createPointAggregationArray(surfaces);
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    public Map<Integer, Double> aggregateRadYear(
      Function<AggregationPointResultSet, Integer> groupById,
      ToDoubleFunction<AggregationPointResultSetRadiation> toDouble) {

        // Map<cityObjectId, globalRadYear>
        // @formatter:off
        ConcurrentMap<Integer, Double> map =
          aggregationPointList.parallelStream().unordered().
            collect(
              Collectors.groupingByConcurrent(
                groupById,
                Collectors.summingDouble(toDouble)
              )
            );

        // @formatter:on
        return map;
    }

    public Map<Integer, Double> aggregateRadYear(
      Predicate<AggregationPointResultSet> filterBy,
      Function<AggregationPointResultSet, Integer> groupById,
      ToDoubleFunction<AggregationPointResultSetRadiation> toDouble) {

        // Map<cityObjectId, globalRadYear>
        // @formatter:off
        ConcurrentMap<Integer, Double> map =
          aggregationPointList.parallelStream().
            filter(filterBy).
            unordered().
            collect(
              Collectors.groupingByConcurrent(
                groupById,
                Collectors.summingDouble(toDouble)
              )
            );

        // @formatter:on
        return map;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Map<Integer, Map<Integer, Double>> aggregateRadMonth(
      Predicate<AggregationPointResultSet> filterBy,
      Function<AggregationPointResultSet, Integer> groupBy,
      ToDoubleFunction<AggregationPointResultSetRadiation> toDouble) {

        // Map<themaitcId, Map<month,directRadMonth>>

        // @formatter:off
        ConcurrentMap<Integer, ConcurrentMap<Integer, Double>> map =
          aggregationPointList.parallelStream().
            filter(filterBy).
            unordered().
            collect(
              Collectors.groupingByConcurrent(
                groupBy,
                Collectors.groupingByConcurrent(
                  AggregationPointResultSetRadiation::getMonth,
                  Collectors.summingDouble(toDouble)
                )
              )
            );

        // @formatter:on
        return (Map) map;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Map<Integer, Map<Integer, Double>> aggregateRadMonth(
      Function<AggregationPointResultSet, Integer> groupBy,
      ToDoubleFunction<AggregationPointResultSetRadiation> toDouble) {

        // Map<themaitcId, Map<month,directRadMonth>>

        // @formatter:off
        ConcurrentMap<Integer, ConcurrentMap<Integer, Double>> map =
          aggregationPointList.parallelStream().
            unordered().
            collect(
              Collectors.groupingByConcurrent(
                groupBy,
                Collectors.groupingByConcurrent(
                  AggregationPointResultSetRadiation::getMonth,
                  Collectors.summingDouble(toDouble)
                )
              )
            );

        // @formatter:on
        return (Map) map;
    }

    // private methods ----------------------------------------------------------
    private void createPointAggregationArray(Surfaces surfaces) {
        for (Surface surface : surfaces.getSurfaces()) {
            for (int i = 1; i <= 12; i++) {
                final int month = i;
                surface.getPoints().parallelStream()
                  .forEach(pt -> aggregationPointList
                    .add(new AggregationPointResultSetRadiation(surface, pt,
                      month)));
            }
        }
    }

    // getter -------------------------------------------------------------------

    /**
     * @return the aggregationPointList
     */
    public List<AggregationPointResultSetRadiation> getAggregationPointList() {
        return aggregationPointList;
    }

    // setter -------------------------------------------------------------------

    /**
     * @param aggregationPointList the aggregationPointList to set
     */
    public void setAggregationPointList(
      List<AggregationPointResultSetRadiation> aggregationPointList) {
        this.aggregationPointList = aggregationPointList;
    }
}
