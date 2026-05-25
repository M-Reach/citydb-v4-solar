package result;

import geometry.point.SurfacePoint;
import util.Median;

import java.util.DoubleSummaryStatistics;
import java.util.List;

public class SkyViewFactorStatistics {
    // private members ----------------------------------------------------------
    private double min;
    private double avg;
    private double median;
    private double max;

    // constructor --------------------------------------------------------------

    /**
     * Initializes {@link SkyViewFactorStatistics} with default value (-999) for
     * all attributes.
     */
    public SkyViewFactorStatistics() {
        this.min = -999;
        this.avg = -999;
        this.median = -999;
        this.max = -999;
    }

    /**
     * Initializes {@link SkyViewFactorStatistics} object based on a List of
     * {@link SurfacePoint}s. <br>
     * <br>
     * <b>Note:</b><br>
     * Only visible surface points (SkyViewFactor > 0) are included in stats
     * calculation.
     *
     * @param points
     *          {@link List} of {@link SurfacePoint}s
     */
    // public SkyViewFactorStatistics(List<SurfacePoint> points) {
    //
    // DoubleSummaryStatistics stats = points.parallelStream()
    // .mapToDouble( pt -> pt.getResultSet().getSkyViewFactor() )
    // .filter( dbl -> dbl > 0 ).summaryStatistics();
    //
    // this.min = stats.getMin();
    // this.max = stats.getMax();
    // this.avg = stats.getAverage();
    // setMedian( points );
    // }

    /**
     * Initializes {@link SkyViewFactorStatistics} object based on a List of
     * {@link AggregationPointResultSetSVF}s. <br>
     * <br>
     * <b>Note:</b><br>
     * Only visible surface points (SkyViewFactor > 0) are included in stats
     * calculation.
     *
     * @param aggPoints {@link List} of {@link AggregationPointResultSetSVF}s
     */
    public SkyViewFactorStatistics(List<AggregationPointResultSetSVF> aggPoints) {
        DoubleSummaryStatistics stats = aggPoints.parallelStream()
          .filter(pt -> pt.getSkyViewFactor() > 0)
          .mapToDouble(pt -> pt.getSkyViewFactor()).summaryStatistics();

        // TODO possibly unneeded filter operation

        this.min = stats.getMin();
        this.max = stats.getMax();
        this.avg = stats.getAverage();
        setMedian(aggPoints);
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------

    /**
     * Computes median based on a List of {@link SurfacePoint}s. <br>
     * <br>
     * <b>Note:</b><br>
     * Only visible surface points (SkyViewFactor > 0) are included in stats
     * calculation.
     *
     * @param points {@link List} of {@link SurfacePoint}s
     */
    private void setMedian(List<AggregationPointResultSetSVF> points) {
        this.median = Median.medianPreSorted(
          points.parallelStream().filter(pt -> pt.getSkyViewFactor() > 0)
            .mapToDouble(pt -> pt.getSkyViewFactor()).sorted().toArray());
        // TODO possibly unneeded filter operation
    }

    // getter -------------------------------------------------------------------

    /**
     * @return the min
     */
    public double getMin() {
        return min;
    }

    /**
     * @return the avg
     */
    public double getAvg() {
        return avg;
    }

    /**
     * @return the median
     */
    public double getMedian() {
        return median;
    }

    /**
     * @return the max
     */
    public double getMax() {
        return max;
    }

    // setter -------------------------------------------------------------------

    /**
     * @param min the min to set
     */
    public void setMin(double min) {
        this.min = min;
    }

    /**
     * @param avg the avg to set
     */
    public void setAvg(double avg) {
        this.avg = avg;
    }

    /**
     * @param median the median to set
     */
    public void setMedian(double median) {
        this.median = median;
    }

    /**
     * @param max the max to set
     */
    public void setMax(double max) {
        this.max = max;
    }
}
