package result.aggregation;

import geometry.surface.Surface;
import geometry.surface.Surfaces;

import java.sql.Connection;


public class DefaultResultProcessor implements ResultProcessor {

    // private members ----------------------------------------------------------
    private Surfaces surfaces;

    // constructor --------------------------------------------------------------
    public DefaultResultProcessor() {
    }

    public DefaultResultProcessor(Surfaces surfaces) {
        super();
        this.surfaces = surfaces;
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    /*
     * (non-Javadoc)
     * @see result.aggregation.ResultProcessor#aggregateAndWriteToDB()
     */
    @Override
    public void aggregateAndWriteToDB() {
        // TODO Auto-generated method stub

    }

    /*
     * (non-Javadoc)
     * @see result.aggregation.ResultProcessor#aggregateAndWriteToDB(java.sql.
     * Connection)
     */
    @Override
    public void aggregateAndWriteToDB(Connection con) {
        // TODO Auto-generated method stub

    }

    // package methods ----------------------------------------------------------

    /**
     * counts unique buildings.
     *
     * @return the count
     */
    int countUniqueBuildings() {
        return (int) surfaces.getSurfaces().parallelStream()
          .mapToInt(Surface::getBuildingRootId).distinct().count();
    }

    /**
     * *
     *
     * @return <code>int[]</code> of unique building IDs
     */
    int[] uniqueBuildingIds() {
        return surfaces.getSurfaces().parallelStream()
          .mapToInt(Surface::getBuildingRootId).distinct().toArray();
    }

    // private methods ----------------------------------------------------------

    // getter -------------------------------------------------------------------
    public Surfaces getSurfaces() {
        return surfaces;
    }

    // setter -------------------------------------------------------------------
    public void setSurfaces(Surfaces surfaces) {
        this.surfaces = surfaces;
    }
}
