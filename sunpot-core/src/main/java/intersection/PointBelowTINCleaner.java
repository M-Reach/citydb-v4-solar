package intersection;

import geometry.ray.Ray;
import geometry.sky.sun.SunPoint;
import geometry.surface.Surfaces;
import org.postgis.PGbox2d;


public class PointBelowTINCleaner {

    // private fields -----------------------------------------------------------
    private double skyPointElevationOffset = 300;

    // public methods -----------------------------------------------------------

    /**
     * Delete gridpoints below the tin
     *
     * @param surfaces {@link Surfaces} to clean
     * @param geom     {@link IntersectionGeometries}
     * @param bbox     boundingbox of the selected area
     * @param offset   height of sky point above the highest elevation of the TIN,
     *                 defaults to 300 m
     */
    public void clean(Surfaces surfaces, IntersectionGeometries geom,
                      PGbox2d bbox) throws Error {

        // calculate maximum height of the tin
        double max_height = geom.maxElevation();

        // calculate skypoint
        double mean_x = (bbox.getURT().x - bbox.getLLB().x) / 2 + bbox.getLLB().x;
        double mean_y = (bbox.getURT().y - bbox.getLLB().y) / 2 + bbox.getLLB().y;
        SunPoint sky = new SunPoint(1, mean_x, mean_y,
          max_height + skyPointElevationOffset, 0, 0, 0, 0, 0, 0, 0, 0);

        // delete points below the tin
        for (int i = 0; i < surfaces.getSurfaces().size(); i++) {
            for (int j = 0; j < surfaces.getSurfaces().get(i).getPoints()
              .size(); j++) {

                Ray r = new Ray(surfaces.getSurfaces().get(i).getPoints().get(j),
                  sky);

                if (IntersectionRayTriangle.intersect(r, geom)) {
                    surfaces.getSurfaces().get(i).getPoints().remove(j);
                    j--;
                }
            }
        }
    }

    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    public double getSkyPointElevationOffset() {
        return skyPointElevationOffset;
    }

    // setter -------------------------------------------------------------------
    public void setSkyPointElevationOffset(double skyPointElevationOffset) {
        this.skyPointElevationOffset = skyPointElevationOffset;
    }
}
