package result;

import geometry.point.SurfacePoint;
import geometry.surface.Surface;
import geometry.surface.SurfaceType;


public class AggregationPointResultSet {
    // private members ----------------------------------------------------------
    private double area;
    private int surfaceId;
    private int thematicId;
    private SurfaceType surfaceType;
    private int buidingRootId;

    // constructor --------------------------------------------------------------
    public AggregationPointResultSet(Surface surface, SurfacePoint point) {
        this.area = point.getArea();
        this.surfaceId = surface.getId();
        this.thematicId = surface.getThematicId();
        this.surfaceType = surface.getSurfaceType();
        this.buidingRootId = surface.getBuildingRootId();
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    public double getArea() {
        return area;
    }

    public int getSurfaceId() {
        return surfaceId;
    }

    public int getThematicId() {
        return thematicId;
    }

    public int getBuidingRootId() {
        return buidingRootId;
    }

    public SurfaceType getSurfaceType() {
        return surfaceType;
    }

    // setter -------------------------------------------------------------------
    public void setArea(double area) {
        this.area = area;
    }

    public void setSurfaceId(int surfaceId) {
        this.surfaceId = surfaceId;
    }

    public void setThematicId(int thematicId) {
        this.thematicId = thematicId;
    }

    public void setBuidingRootId(int buidingRootId) {
        this.buidingRootId = buidingRootId;
    }

    public void setSurfaceType(SurfaceType surfaceType) {
        this.surfaceType = surfaceType;
    }
}
