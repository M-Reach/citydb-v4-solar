package result.aggregation;

import result.AggregationPointResultSetRadiation;

import java.util.function.ToDoubleFunction;


public class RadiationToDoubleFunction {
    // private members ----------------------------------------------------------
    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    public static ToDoubleFunction<AggregationPointResultSetRadiation> diffuseRadxArea() {
        return a -> a.getArea() * a.getDiffuseRad();
    }

    public static ToDoubleFunction<AggregationPointResultSetRadiation> directRadxArea() {
        return a -> a.getArea() * a.getDirectRad();
    }

    public static ToDoubleFunction<AggregationPointResultSetRadiation> globalRadxArea() {
        return a -> a.getArea() * a.getGlobalRad();
    }

    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
