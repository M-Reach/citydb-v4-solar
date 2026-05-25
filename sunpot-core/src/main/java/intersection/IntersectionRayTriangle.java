

package intersection;

import com.sun.javafx.geom.Vec3d;
import geometry.ray.Ray;
import octree.Octree;

import java.util.ArrayList;

/**
 * INTERSECTION ALGORITHM FROM MOELLER AND TRUMBORE 'Fast, Minimum Storage Ray
 * Triangle Intersection' 1. Tomas Moeller; Prosolvia Clarus AB Chalmers
 * University of Technology; E-mail: tompa@clarus.se 2. Ben Trumbore; Program of
 * Computer Graphics Cornell University; E-mail: wbt@graphics.cornell.edu
 */

public class IntersectionRayTriangle {

    private static final double eps = 0.000001;

    // class methods ------------------------------------------------------------

    /**
     * Tests a ray defined by its origin and normalized direction for intersection
     * with a set of triangles. <b>Only intersections in the positive direction of
     * the ray </b> will return <code>true</code>!
     *
     * @param ray   Ray
     * @param geoms IntersectionGeometries (Triangles)
     * @return <code>true</code>, if intersection in positive direction of the
     * <code>Ray</code>.
     */
    public static boolean intersect(Ray ray, IntersectionGeometries geoms) {
        boolean isintersected = false;
//        for (Triangle tr : geoms.getIndexedTriangles(ray)) {
//            if (intersect(ray.origin(), ray.normalizedDirection(), tr.getVertex0(),
//                    tr.getVertex1(), tr.getVertex2())) {
//                isintersected = true;
//                break;
//            }
//        }
        return isintersected;
    }

    /**
     * Tests a ray defined by its origin and normalized direction for intersection
     * with a set of triangles. <b>Only intersections in the positive direction of
     * the ray </b> will return <code>true</code>!
     *
     * @param ray      Ray
     * @param geoms    IntersectionGeometries (Triangles)
     * @param cntTests integer storing the number of intersection tests performed
     * @return <code>true</code>, if intersection in positive direction of the
     * <code>Ray</code>.
     */
    public static boolean intersect(Ray ray, IntersectionGeometries geoms,
                                    Long cntTests) {
        boolean isintersected = false;
        for (Octree oc : geoms.getIndices().getIndices()) {
            ArrayList<Triangle> triangles = new ArrayList<>();
            oc.retrieve(triangles, ray);
            for (Triangle tr : triangles) {
                cntTests++;
                if (intersect(ray.origin(), ray.normalizedDirection(), tr.getVertex0(),
                  tr.getVertex1(), tr.getVertex2())) {
                    isintersected = true;
                    break;
                }
            }
        }
        return isintersected;
    }

    /**
     * * Tests a ray defined by its origin and normalized direction for
     * intersection with a triangle. <b>Only intersections in the positive
     * direction of the ray </b> will return <code>true</code>!
     *
     * @param origin    origin point of ray
     * @param direction direction of ray (normalized direction)
     * @param v0        vertex 0 of triangle
     * @param v1        vertex 1 of triangle
     * @param v2        vertex 2 of triangle
     * @return <code>true</code>, if intersection in positive direction of the
     * <code>Ray</code>.
     */
    public static boolean intersect(Vec3d origin, Vec3d direction, Vec3d v0,
                                    Vec3d v1, Vec3d v2) {

        Vec3d e1 = new Vec3d();
        Vec3d e2 = new Vec3d();

        // find vectors for two edges sharing v0
        e1.sub(v1, v0);
        e2.sub(v2, v0);

        Vec3d p = new Vec3d();
        // begin calculating determinant -- also used to calculate U parameter
        p.cross(direction, e2);

        // If determinant is near zero, ray lies in plane of triangle
        double det = e1.dot(p);
        if (det > -eps && det < eps) {
            return false;
        }

        double inv_det = 1.0 / det;

        Vec3d t = new Vec3d();
        // Calculate distance from vert0 to ray origin
        t.sub(origin, v0);

        // Calculate U parameter and test bounds
        double u = t.dot(p) * inv_det;
        if (u < 0.0 || u > 1.0) {
            return false;
        }

        Vec3d q = new Vec3d();

        // Prepare to test V parameter
        q.cross(t, e1);

        // Calculate V parameter and test bounds
        double v = direction.dot(q) * inv_det;
        if (v < 0.0 || (u + v) > 1.0) {
            return false;
        } // Ray intersects triangle
        else {

            // calculate distance between ray origin and intersection point
            return e2.dot(q) * inv_det > 0;
        }
    }

    /**
     * Tests a ray defined by its origin and normalized direction for intersection
     * with a triangle. <b>Only intersections in the positive direction of the ray
     * </b> will return <code>true</code>!
     *
     * @param ray      <code>Ray</code>
     * @param triangle <code>Triangle</code>
     * @return <code>true</code>, if intersection in positive direction of the
     * <code>Ray</code>.
     */
    public static boolean intersect(Ray ray, Triangle triangle) {
        // TODO maybe remove null checks for performance reasons
        boolean isintersected = false;
        if (ray != null && triangle != null
          && intersect(ray.origin(), ray.normalizedDirection(),
          triangle.getVertex0(), triangle.getVertex1(),
          triangle.getVertex2())) {
            isintersected = true;
        }
        return isintersected;
    }

    /**
     * Tests a ray defined by its origin and normalized direction for intersection
     * with a triangle.
     *
     * @param origin              ray origin
     * @param normalizedDirection normalized direction of ray
     * @param v0                  triangle vertex 0
     * @param v1                  triangle vertex 1
     * @param v2                  triangle vertex 2
     * @return 0.0, if for no intersection, > 0 for intersection in positive
     * direction of of the ray, < 0 for intersection in negative direction
     * of the ray.
     */
    public static double intersectDistance(Vec3d origin,
                                           Vec3d normalizedDirection, Vec3d v0, Vec3d v1, Vec3d v2) {

        double distance = 0.0;

        Vec3d e1 = new Vec3d();
        Vec3d e2 = new Vec3d();

        // find vectors for two edges sharing v0
        e1.sub(v1, v0);
        e2.sub(v2, v0);

        Vec3d p = new Vec3d();
        // begin calculating determinant -- also used to calculate U parameter
        p.cross(normalizedDirection, e2);

        // If determinant is near zero, ray lies in plane of triangle
        double det = e1.dot(p);
        if (det > -eps && det < eps) {
            return distance;
        }

        double inv_det = 1.0 / det;

        Vec3d t = new Vec3d();
        // Calculate distance from vert0 to ray origin
        t.sub(origin, v0);

        // Calculate U parameter and test bounds
        double u = t.dot(p) * inv_det;
        if (u < 0.0 || u > 1.0) {
            return distance;
        }

        Vec3d q = new Vec3d();

        // Prepare to test V parameter
        q.cross(t, e1);

        // Calculate V parameter and test bounds
        double v = normalizedDirection.dot(q) * inv_det;
        if (v < 0.0 || (u + v) > 1.0) {
            return distance;
        } // Ray intersects triangle
        else {

            // calculate distance between ray origin and intersection point
            distance = e2.dot(q) * inv_det;
            return distance;
        }
    }

    /**
     * Tests a ray defined by its origin and normalized direction for intersection
     * with a triangle.
     *
     * @param ray      <code>Ray</code>
     * @param triangle <code>Triangle</code>
     * @return 0.0, if for no intersection, > 0 for intersection in positive
     * direction of of the ray, < 0 for intersection in negative direction
     * of the ray.
     */
    public static double intersectDistance(Ray ray, Triangle triangle) {
        return intersectDistance(ray.origin(), ray.normalizedDirection(),
          triangle.getVertex0(), triangle.getVertex1(), triangle.getVertex2());
    }
}
