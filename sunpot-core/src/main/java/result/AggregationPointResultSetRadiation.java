package result;

import geometry.point.SurfacePoint;
import geometry.surface.Surface;


public class AggregationPointResultSetRadiation
  extends AggregationPointResultSet {
    // private members ----------------------------------------------------------
    private int month;
    private double diffuseRad;
    private double directRad;

    // constructor --------------------------------------------------------------
    public AggregationPointResultSetRadiation(Surface surface, SurfacePoint point,
                                              int month) {
        super(surface, point);
        this.month = month;
        this.diffuseRad = point.getResultSet().diffuseRadMonth(month);
        this.directRad = point.getResultSet().directRadMonth(month);
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    public double getGlobalRad() {
        return diffuseRad + directRad;
    }

    // getter -------------------------------------------------------------------
    public int getMonth() {
        return month;
    }

    public double getDiffuseRad() {
        return diffuseRad;
    }

    public double getDirectRad() {
        return directRad;
    }

    // setter -------------------------------------------------------------------
    public void setMonth(int month) {
        this.month = month;
    }

    public void setDiffuseRad(double diffuseRad) {
        this.diffuseRad = diffuseRad;
    }

    public void setDirectRad(double directRad) {
        this.directRad = directRad;
    }
}
