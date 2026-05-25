package result.aggregation.svf;

import geometry.surface.Surface;
import geometry.surface.Surfaces;
import result.AggregationPointResultSet;
import result.AggregationPointResultSetSVF;
import result.SkyViewFactorStatistics;

import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;


public class SVFAggregator {
    // private members ----------------------------------------------------------
    private List<AggregationPointResultSetSVF> aggregationPointList = Collections
      .synchronizedList(new ArrayList<AggregationPointResultSetSVF>());

    // constructor --------------------------------------------------------------
    public SVFAggregator(Surfaces surfaces) {
        createPointAggregationArray(surfaces);
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    public Map<Integer, SkyViewFactorStatistics> aggregatePerSurface(
      Function<AggregationPointResultSet, Integer> groupBy) {

        // @formatter:off
        ConcurrentMap<Integer, List<AggregationPointResultSetSVF>> pointsPerSurfaceMap =
          aggregationPointList.parallelStream().
            unordered().
            collect(
              Collectors.groupingByConcurrent(
                groupBy,
                Collectors.toCollection(
                  () -> Collections.synchronizedList(new ArrayList<>())
                )
              )
            );

        // @formatter:on

        Map<Integer, SkyViewFactorStatistics> svfStatsMap = new HashMap<>();
        pointsPerSurfaceMap.forEach((cityObjectId, list) -> svfStatsMap
          .put(cityObjectId, new SkyViewFactorStatistics(list)));

        return svfStatsMap;
    }

    public Map<Integer, SkyViewFactorStatistics> aggregatePerSurface(
      Predicate<AggregationPointResultSet> filterBy,
      Function<AggregationPointResultSet, Integer> groupBy) {

        // @formatter:off
        ConcurrentMap<Integer, List<AggregationPointResultSetSVF>> pointsPerSurfaceMap =
          aggregationPointList.parallelStream().
            filter(filterBy).
            unordered().
            collect(
              Collectors.groupingByConcurrent(
                groupBy,
                Collectors.toCollection(
                  () -> Collections.synchronizedList(new ArrayList<>())
                )
              )
            );

        // @formatter:on

        Map<Integer, SkyViewFactorStatistics> svfStatsMap = new HashMap<>();
        pointsPerSurfaceMap.forEach((cityObjectId, list) -> svfStatsMap
          .put(cityObjectId, new SkyViewFactorStatistics(list)));

        return svfStatsMap;
    }

    // private methods ----------------------------------------------------------

    /**
     * Note: No invisible points. Points with SVF <= 0 are filtered!
     *
     * @param surfaces
     */
    private void createPointAggregationArray(Surfaces surfaces) {
        for (Surface surface : surfaces.getSurfaces()) {
            surface.getPoints().parallelStream()
              .filter(pt -> pt.getResultSet().getSkyViewFactor() > 0)
              .forEach(pt -> aggregationPointList
                .add(new AggregationPointResultSetSVF(surface, pt)));
        }
    }

    // getter -------------------------------------------------------------------

    /**
     * @return the aggregationPointList
     */
    public List<AggregationPointResultSetSVF> getAggregationPointList() {
        return aggregationPointList;
    }

    // setter -------------------------------------------------------------------

    /**
     * @param aggregationPointList the aggregationPointList to set
     */
    public void setAggregationPointList(
      List<AggregationPointResultSetSVF> aggregationPointList) {
        this.aggregationPointList = aggregationPointList;
    }
}
