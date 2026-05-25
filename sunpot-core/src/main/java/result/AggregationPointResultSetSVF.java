package result;

import geometry.point.SurfacePoint;
import geometry.surface.Surface;


public class AggregationPointResultSetSVF extends AggregationPointResultSet {
    // private members ----------------------------------------------------------
    private double skyViewFactor;

    // constructor --------------------------------------------------------------
    public AggregationPointResultSetSVF(Surface surface, SurfacePoint point) {
        super(surface, point);
        this.skyViewFactor = point.getResultSet().getSkyViewFactor();
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    public double getSkyViewFactor() {
        return skyViewFactor;
    }

    // setter -------------------------------------------------------------------
    public void setSkyViewFactor(double skyViewFactor) {
        this.skyViewFactor = skyViewFactor;
    }
}
