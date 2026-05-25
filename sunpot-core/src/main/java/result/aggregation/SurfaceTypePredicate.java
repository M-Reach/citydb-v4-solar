package result.aggregation;

import geometry.surface.SurfaceType;
import result.AggregationPointResultSet;

import java.util.function.Predicate;


public class SurfaceTypePredicate {
    // private members ----------------------------------------------------------
    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    public static Predicate<AggregationPointResultSet> isWallSurface() {
        return p -> p.getSurfaceType() == SurfaceType.WallSurface;
    }

    public static Predicate<AggregationPointResultSet> isRoofSurface() {
        return p -> p.getSurfaceType() == SurfaceType.RoofSurface;
    }
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
