package intersection;

import com.sun.javafx.geom.Vec3d;
import geometry.point.SurfacePoint;
import geometry.ray.Ray;
import geometry.sky.sun.SunPoint;
import org.junit.Assert;
import org.junit.Test;

public class IntersectionRayTriangleTest {

    @Test
    public void intersectsTest() {

        // test triangle ----------------------------------------------------------
        Vec3d v0 = new Vec3d(0, 1, 0);
        Vec3d v1 = new Vec3d(2, 1, 0);
        Vec3d v2 = new Vec3d(1, 1, 1);

        // triangle RHR
        Triangle t0 = new Triangle(0, v0, v1, v2);

        // triangle, opposite RHR
        Triangle t1 = new Triangle(1, v2, v1, v0);

        // test ray ---------------------------------------------------------------
        // origin
        Vec3d origin = new Vec3d(1, 0, 0.5);

        // targets
        Vec3d target0 = new Vec3d(1, 1, 0.5);     // towards triangle
        Vec3d target1 = new Vec3d(1, -1, 0.5);    // away from triangle
        Vec3d target2 = new Vec3d(2, 0, 0);       // no intersection
        Vec3d target_touch = new Vec3d(0.5, 1, 0);    // touches line
        Vec3d target_corner = new Vec3d(1, 1, 1);    // touches corner

        // rays
        Ray ray_toTriangle = new Ray(
          new SurfacePoint(0, origin.x, origin.y, origin.z, 0), new SunPoint(0,
          target0.x, target0.x, target0.x, 0, 0, 0, 0, 0, 0, 0, 0));

        Ray ray_awayfromTriangle = new Ray(
          new SurfacePoint(0, origin.x, origin.y, origin.z, 0), new SunPoint(0,
          target1.x, target1.y, target1.z, 0, 0, 0, 0, 0, 0, 0, 0));

        Ray ray_nointersection = new Ray(
          new SurfacePoint(0, origin.x, origin.y, origin.z, 0), new SunPoint(0,
          target2.x, target2.y, target2.z, 0, 0, 0, 0, 0, 0, 0, 0));

        Ray ray_touch = new Ray(
          new SurfacePoint(0, origin.x, origin.y, origin.z, 0),
          new SunPoint(0, target_touch.x, target_touch.y, target_touch.z, 0, 0,
            0, 0, 0, 0, 0, 0));

        Ray ray_corner = new Ray(
          new SurfacePoint(0, origin.x, origin.y, origin.z, 0),
          new SunPoint(0, target_corner.x, target_corner.y, target_corner.z, 0,
            0, 0, 0, 0, 0, 0, 0));

        // intersection test ------------------------------------------------------
        boolean res0 = IntersectionRayTriangle.intersect(ray_toTriangle, t0);
        boolean res1 = IntersectionRayTriangle.intersect(ray_awayfromTriangle,
          t0);
        boolean res2 = IntersectionRayTriangle.intersect(ray_nointersection, t0);

        boolean res3 = IntersectionRayTriangle.intersect(ray_toTriangle, t1);
        boolean res4 = IntersectionRayTriangle.intersect(ray_awayfromTriangle,
          t1);
        boolean res5 = IntersectionRayTriangle.intersect(ray_nointersection, t1);
        boolean res_touch = IntersectionRayTriangle.intersect(ray_touch, t0);
        boolean res_touch_corner = IntersectionRayTriangle.intersect(ray_corner,
          t0);

        Assert.assertTrue("Ray pointing towards triangle should intserect.",
          res0);
        Assert.assertTrue("Ray pointing away from triangle should not intserect.",
          !res1);
        Assert.assertTrue("Ray not intersecting triangle should not intserect.",
          !res2);

        Assert.assertTrue("Ray pointing towards triangle should intserect.",
          res3);
        Assert.assertTrue("Ray pointing away from triangle should not intserect.",
          !res4);
        Assert.assertTrue("Ray not intersecting triangle should not intserect.",
          !res5);

        Assert.assertTrue("Ray touching should intersect.", res_touch);

        Assert.assertTrue("Ray touching corner should intersect.",
          res_touch_corner);
    }

    @Test
    public void intersectDistance() {

        // test triangle ----------------------------------------------------------
        Vec3d v0 = new Vec3d(0, 1, 0);
        Vec3d v1 = new Vec3d(2, 1, 0);
        Vec3d v2 = new Vec3d(2, 1, 1);

        // triangle RHR
        Triangle t0 = new Triangle(1, v0, v1, v2);

        // triangle, opposite RHR
        Triangle t1 = new Triangle(1, v2, v1, v0);

        // test ray ---------------------------------------------------------------
        Vec3d origin = new Vec3d(1, 0, 0.5);

        Vec3d target0 = new Vec3d(1, 1, 0.5);     // towards triangle
        Vec3d target1 = new Vec3d(1, -1, 0.5);    // away from triangle
        Vec3d target2 = new Vec3d(2, 0, 0);       // no intersection

        Ray ray_toTriangle = new Ray(
          new SurfacePoint(0, origin.x, origin.y, origin.z, 0), new SunPoint(0,
          target0.x, target0.y, target0.z, 0, 0, 0, 0, 0, 0, 0, 0));

        Ray ray_awayfromTriangle = new Ray(
          new SurfacePoint(0, origin.x, origin.y, origin.z, 0), new SunPoint(0,
          target1.x, target1.y, target1.z, 0, 0, 0, 0, 0, 0, 0, 0));

        Ray ray_nointersection = new Ray(
          new SurfacePoint(0, origin.x, origin.y, origin.z, 0), new SunPoint(0,
          target2.x, target2.y, target2.z, 0, 0, 0, 0, 0, 0, 0, 0));

        // intersection test ------------------------------------------------------
        double res0 = IntersectionRayTriangle.intersectDistance(ray_toTriangle,
          t0);

        double res06 = IntersectionRayTriangle.intersectDistance(ray_toTriangle,
          t0);

        double res07 = IntersectionRayTriangle
          .intersectDistance(ray_awayfromTriangle, t0);
        double res08 = IntersectionRayTriangle
          .intersectDistance(ray_awayfromTriangle, t1);

        double res1 = IntersectionRayTriangle
          .intersectDistance(ray_awayfromTriangle, t0);

        double res2 = IntersectionRayTriangle.intersectDistance(ray_nointersection,
          t0);

        double res3 = IntersectionRayTriangle.intersectDistance(ray_toTriangle,
          t1);
        double res4 = IntersectionRayTriangle
          .intersectDistance(ray_awayfromTriangle, t1);

        double res5 = IntersectionRayTriangle.intersectDistance(ray_nointersection,
          t1);

        Assert.assertEquals("Ray pointing towards triangle should intserect.", 1.,
          res0, 0);

        Assert.assertEquals(
          "Ray pointing away from triangle should not intserect.", res1, -1., 0);

        Assert.assertEquals("Ray not intersecting triangle should not intserect.",
          0., res2, 0.);

        Assert.assertEquals("Ray pointing towards triangle should intserect.", 1.,
          res3, 0.);

        Assert.assertEquals(
          "Ray pointing away from triangle should not intserect.", -1., res4, 0);

        Assert.assertEquals("Ray not intersecting triangle should not intserect.",
          0., res5, 0.);

        Assert.assertEquals("Ray pointing towards triangle should intserect.", 1.,
          res06, 0);

        Assert.assertEquals(
          "Ray pointing away from triangle should not intserect.", -1., res07,
          0);

        Assert.assertEquals(
          "Ray pointing away from triangle should not intserect.", -1., res08,
          0);
    }
}
