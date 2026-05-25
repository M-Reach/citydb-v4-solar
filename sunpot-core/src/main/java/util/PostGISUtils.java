package util;

import org.postgis.PGbox2d;
import org.postgis.Point;

public class PostGISUtils {
    /**
     * Create a 2D BoundingBox around a circle.
     *
     * @param pt     center of the circle
     * @param radius radius [m] of the circle
     * @return PostGIS Box2D
     */
    public static PGbox2d getBBox2D(Point pt, double radius) {
        Point llb = new Point(pt.x - radius, pt.y - radius);
        llb.setSrid(pt.getSrid());
        Point urt = new Point(pt.x + radius, pt.y + radius);
        urt.setSrid(pt.getSrid());
        return new PGbox2d(llb, urt);
    }
}
