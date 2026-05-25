
package geometry;

import com.sun.javafx.geom.Vec2d;
import com.sun.javafx.geom.Vec3d;
import geometry.ray.Ray;
import intersection.Triangle;
import org.postgis.*;
import util.NumberFormatUtil;

public class BBox {

    private static final double eps = 0.000001;
    // BoundingBox values
    private double xmin;
    private double xmax;
    private double ymin;
    private double ymax;
    private double zmin;
    private double zmax;
    private int SRID = 0;
    private Triangle[] triangles;

    /**
     * empty constructor
     */
    public BBox() {
        this.xmin = Double.POSITIVE_INFINITY;
        this.ymin = Double.POSITIVE_INFINITY;
        this.zmin = Double.POSITIVE_INFINITY;
        this.xmax = Double.NEGATIVE_INFINITY;
        this.ymax = Double.NEGATIVE_INFINITY;
        this.zmax = Double.NEGATIVE_INFINITY;
    }

    /**
     * Construct BBox from PostGIS BBox2D
     *
     * @param bbox2d
     */
    public BBox(PGbox2d bbox2d) {
        this.xmin = bbox2d.getLLB().getX();
        this.xmax = bbox2d.getURT().getX();
        this.ymin = bbox2d.getLLB().getY();
        this.ymax = bbox2d.getURT().getY();
        this.zmin = Double.NEGATIVE_INFINITY;
        this.zmax = Double.POSITIVE_INFINITY;
        SRID = bbox2d.getLLB().getSrid();
    }

    /**
     * Construct BBox from PostGIS BBox3D
     *
     * @param bbox3d
     */
    public BBox(PGbox3d bbox3d) {
        this.xmin = bbox3d.getLLB().getX();
        this.xmax = bbox3d.getURT().getX();
        this.ymin = bbox3d.getLLB().getY();
        this.ymax = bbox3d.getURT().getY();
        this.zmin = bbox3d.getLLB().getZ();
        this.zmax = bbox3d.getURT().getZ();
        SRID = bbox3d.getLLB().getSrid();
    }

    /**
     * Constructor for Triangles.
     *
     * @param triangle
     */
    public BBox(Triangle triangle) {
        setBBoxParameters(triangle);
    }

    /**
     * Constructor for Rays denoted as Vec3d origin, Vec3d target. This
     * constructor is initializing the BBox triangles.
     *
     * @param origin
     * @param target
     */
    public BBox(Vec3d origin, Vec3d target) {
        setBBoxParameters(origin, target);
        triangles = new Triangle[12];
        this.initBBoxTriangles();
    }

    /**
     * Constructor for Rays denoted as Vec2d origin, Vec2d target.
     *
     * @param origin
     * @param target
     */
    public BBox(Vec2d origin, Vec2d target) {
        setBBoxParameters(origin, target);
    }

    /**
     * Constructor for Rays.
     *
     * @param ray
     */
    public BBox(Ray ray) {
        setBBoxParameters(ray.origin(), ray.target());
    }

    public int getSRID() {
        return SRID;
    }

    public void setSRID(int SRID) {
        this.SRID = SRID;
    }

    /**
     * Setting the BoundingBox for a given triangle. This private method is called
     * by the constructor public BBox(Triangle triangle).
     *
     * @param triangle
     */
    private void setBBoxParameters(Triangle triangle) {
        xmin = Math.min(triangle.getVertex0().x,
          Math.min(triangle.getVertex1().x, triangle.getVertex2().x));
        xmax = Math.max(triangle.getVertex0().x,
          Math.max(triangle.getVertex1().x, triangle.getVertex2().x));
        ymin = Math.min(triangle.getVertex0().y,
          Math.min(triangle.getVertex1().y, triangle.getVertex2().y));
        ymax = Math.max(triangle.getVertex0().y,
          Math.max(triangle.getVertex1().y, triangle.getVertex2().y));
        zmin = Math.min(triangle.getVertex0().z,
          Math.min(triangle.getVertex1().z, triangle.getVertex2().z));
        zmax = Math.max(triangle.getVertex0().z,
          Math.max(triangle.getVertex1().z, triangle.getVertex2().z));
    }

    /**
     * Setting the BoundingBox for a ray of two vectors. This private method is
     * called by the constructor public BBox(Vec3d origin, Vec3d target).
     *
     * @param origin
     * @param target
     */
    private void setBBoxParameters(Vec3d origin, Vec3d target) {
        xmin = Math.min(origin.x, target.x);
        xmax = Math.max(origin.x, target.x);
        ymin = Math.min(origin.y, target.y);
        ymax = Math.max(origin.y, target.y);
        zmin = Math.min(origin.z, target.z);
        zmax = Math.max(origin.z, target.z);
    }

    /**
     * Setting the BoundingBox for a ray of two vectors. This private method is
     * called by the constructor public BBox(Vec2d origin, Vec2d target).
     * IMPORTANT: zmin and zmax is set to 0.
     *
     * @param origin
     * @param target
     */
    private void setBBoxParameters(Vec2d origin, Vec2d target) {
        xmin = Math.min(origin.x, target.x);
        xmax = Math.max(origin.x, target.x);
        ymin = Math.min(origin.y, target.y);
        ymax = Math.max(origin.y, target.y);
        zmin = 0;
        zmax = 0;
    }

    /**
     * Deprecated method: Test for intersection with another BBox. A
     *
     * @param interbox
     * @return
     */
    @Deprecated
    public boolean intersectsBBox2(BBox interbox) {
        boolean intersect = false;
        if ((((interbox.xmin >= this.xmin & interbox.xmin <= this.xmax)
          | (interbox.xmax >= this.xmin & interbox.xmax <= this.xmax))
          & ((interbox.ymin >= this.ymin & interbox.ymin <= this.ymax)
          | (interbox.ymax >= this.ymin & interbox.ymax <= this.ymax))
          & ((interbox.zmin >= this.zmin & interbox.zmin <= this.zmax)
          | (interbox.zmax >= this.zmin & interbox.zmax <= this.zmax)))
          | (((this.xmin >= interbox.xmin & this.xmin <= interbox.xmax)
          | (this.xmax >= interbox.xmin & this.xmax <= interbox.xmax))
          & ((this.ymin >= interbox.ymin & this.ymin <= interbox.ymax)
          | (this.ymax >= interbox.ymin & this.ymax <= interbox.ymax))
          & ((this.zmin >= interbox.zmin & this.zmin <= interbox.zmax)
          | (this.zmax >= interbox.zmin
          & this.zmax <= interbox.zmax)))) {
            intersect = true;
        }
        return intersect;
    }

    /**
     * Calculate all 8 triangles for the BBox.
     */
    private void initBBoxTriangles() {
        triangles[0] = new Triangle(0, new Vec3d(xmin, ymin, zmin),
          new Vec3d(xmax, ymin, zmin), new Vec3d(xmin, ymin, zmax));

        triangles[1] = new Triangle(1, new Vec3d(xmin, ymin, zmax),
          new Vec3d(xmax, ymin, zmin), new Vec3d(xmax, ymin, zmax));

        triangles[2] = new Triangle(2, new Vec3d(xmax, ymin, zmin),
          new Vec3d(xmax, ymax, zmin), new Vec3d(xmax, ymin, zmax));

        triangles[3] = new Triangle(3, new Vec3d(xmax, ymin, zmax),
          new Vec3d(xmax, ymax, zmin), new Vec3d(xmax, ymax, zmax));

        triangles[4] = new Triangle(4, new Vec3d(xmax, ymax, zmin),
          new Vec3d(xmin, ymax, zmax), new Vec3d(xmax, ymax, zmax));

        triangles[5] = new Triangle(5, new Vec3d(xmax, ymax, zmin),
          new Vec3d(xmin, ymax, zmin), new Vec3d(xmin, ymax, zmax));

        triangles[6] = new Triangle(6, new Vec3d(xmin, ymax, zmin),
          new Vec3d(xmin, ymin, zmin), new Vec3d(xmin, ymin, zmax));

        triangles[7] = new Triangle(7, new Vec3d(xmin, ymax, zmin),
          new Vec3d(xmin, ymin, zmax), new Vec3d(xmin, ymax, zmax));

        triangles[8] = new Triangle(8, new Vec3d(xmin, ymin, zmax),
          new Vec3d(xmax, ymin, zmax), new Vec3d(xmin, ymax, zmax));

        triangles[9] = new Triangle(9, new Vec3d(xmax, ymin, zmax),
          new Vec3d(xmax, ymax, zmax), new Vec3d(xmin, ymax, zmax));

        triangles[10] = new Triangle(10, new Vec3d(xmax, ymin, zmin),
          new Vec3d(xmin, ymin, zmin), new Vec3d(xmin, ymax, zmin));

        triangles[11] = new Triangle(11, new Vec3d(xmax, ymin, zmin),
          new Vec3d(xmin, ymax, zmin), new Vec3d(xmax, ymax, zmin));
    }

    /**
     * Overloaded method for intersection test for a given ray with all triangles
     * of this bounding box instance. Call this method from BBox instance!
     *
     * @param ray
     * @return
     */
    public boolean intersect(Ray ray) {
        boolean isintersected = false;
        // for ( Triangle tr : this.inters_geom.getTriangles() ) {
        for (Triangle tr : triangles) {
            if (intersect(ray.origin(), ray.normalizedDirection(), tr.getVertex0(),
              tr.getVertex1(), tr.getVertex2())) {
                isintersected = true;
                break;
            }
        }
        return isintersected;
    }

    /**
     * Intersection test for a given ray with all triangles of this bounding box
     * instance.
     *
     * @param origin
     * @param direction
     * @param v0
     * @param v1
     * @param v2
     * @return
     */
    private boolean intersect(Vec3d origin, Vec3d direction, Vec3d v0, Vec3d v1,
                              Vec3d v2) {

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
     * Test for intersection with another BBox.
     *
     * @param interbox
     * @return
     */
    public boolean intersectsBBox(BBox interbox) {
        return (this.xmax >= interbox.xmin && this.xmin <= interbox.xmax
          && this.ymax >= interbox.ymin && this.ymin <= interbox.ymax
          && this.zmax >= interbox.zmin && this.zmin <= interbox.zmax);
    }

    /**
     * Test for centerpoint of the given BBox. Returns true if the centerpoint
     * lies within the BBOX. ATTENTION: THIS TEST IS ONLY VALID FOR A 2D
     * PROJECTION OF THE BOUNDINGBOX (extend: x-axis and y-axis)
     *
     * @param interbox
     * @return
     */
    @Deprecated
    public boolean belongsToBBox2D(BBox interbox) {
        boolean belongsTo = false;
        Vec3d centerpoint = interbox.getCenterPointOfBBox();
        double x = centerpoint.x;
        double y = centerpoint.y;
        if ((x >= xmin & x <= xmax) && (y >= ymin & y <= ymax)) {
            belongsTo = true;
        }
        return belongsTo;
    }

    /**
     * Increases the size of the {@link BBox}, if it is bigger that this instances BBox.
     *
     * @param updater
     */
    public void updateBBox(BBox updater) {
        if (updater.xmin < xmin) {
            this.xmin = updater.xmin;
        }
        if (updater.ymin < ymin) {
            this.ymin = updater.ymin;
        }
        if (updater.zmin < zmin) {
            this.zmin = updater.zmin;
        }
        if (updater.xmax > xmax) {
            this.xmax = updater.xmax;
        }
        if (updater.ymax > ymax) {
            this.ymax = updater.ymax;
        }
        if (updater.zmax > zmax) {
            this.zmax = updater.zmax;
        }
    }

    /**
     * Expands the Boundingbox by the given factor.
     *
     * @param exp
     */
    public void expandBBox(double exp) {
        this.xmin -= exp;
        this.ymin -= exp;
        this.zmin -= exp;
        this.xmax += exp;
        this.ymax += exp;
        this.zmax += exp;
    }

    /**
     * Returns the lower lefft point of BBox.
     *
     * @return
     */
    public Vec3d getLowerLeftBottomPoint() {
        return new Vec3d(xmin, ymin, zmin);
    }

    /**
     * Returns the upper right point of BBox.
     *
     * @return
     */
    public Vec3d getUpperRightTopPoint() {
        return new Vec3d(xmax, ymax, zmax);
    }

    /**
     * Returns the centerpoint of the Bounding Box.
     *
     * @return
     */
    public Vec3d getCenterPointOfBBox() {
        Vec3d centerpoint = new Vec3d();
        centerpoint.x = xmax - ((xmax - xmin) / 2);
        centerpoint.y = ymax - ((ymax - ymin) / 2);
        centerpoint.z = zmax - ((zmax - zmin) / 2);
        return centerpoint;
    }

    /**
     * Returns the width X of the 2D projection of the bounding box. ATTENTION:
     * This function returns the width based on the x values of the BBOX
     *
     * @return
     */
    public double getWidthX() {
        double widthx = 0.0;
        widthx = xmax - xmin;
        return widthx;
    }

    /**
     * Returns the width Y of the 2D projection of the bounding box. ATTENTION:
     * This function returns the width based on the Y values of the BBOX
     *
     * @return
     */
    public double getWidthY() {
        double widthy = 0.0;
        widthy = ymax - ymin;
        return widthy;
    }

    /**
     * Returns the width Z of the 2D projection of the bounding box. ATTENTION:
     * This function returns the width based on the z values of the BBOX
     *
     * @return
     */
    public double getWidthZ() {
        double widthx = 0.0;
        widthx = zmax - zmin;
        return widthx;
    }

    /**
     * Returns the Bounding Box as PostGIS type.
     *
     * @return
     */
    public PGbox2d getPGbox2d() {
        Point llb = new Point(xmin, ymin);
        llb.setSrid(SRID);
        Point urt = new Point(xmax, ymax);
        urt.setSrid(SRID);
        return new PGbox2d(llb, urt);
    }

    /**
     * Returns the Bounding Box as PostGIS type.
     *
     * @return
     */
    public PGbox3d getPGbox3d() {
        Point llb = new Point(xmin, ymin, zmin);
        llb.setSrid(SRID);
        Point urt = new Point(xmax, ymax, zmax);
        urt.setSrid(SRID);
        return new PGbox3d(llb, urt);
    }

    /**
     * Returns the polygon of the bounding box footprint based on zmin.
     *
     * @return
     */
    public Polygon getFootprintPolygon() {
        Point p1 = new Point(xmin, ymin, zmin);
        Point p2 = new Point(xmax, ymin, zmin);
        Point p3 = new Point(xmax, ymax, zmin);
        Point p4 = new Point(xmin, ymax, zmin);
        Point[] points = {p1, p2, p3, p4, p1};
        LinearRing linearring = new LinearRing(points);
        LinearRing[] linearrings = {linearring};
        Polygon pg = new Polygon(linearrings);
        pg.setSrid(SRID);
        return pg;
    }

    /**
     * Returns xmin of BoundingBox.
     *
     * @return
     */
    public double getXmin() {
        return xmin;
    }

    /**
     * Sets xmin of BoundingBox.
     *
     * @param xmin
     */
    public void setXmin(double xmin) {
        this.xmin = xmin;
    }

    /**
     * Returns xmax of BoundingBox.
     *
     * @return
     */
    public double getXmax() {
        return xmax;
    }

    /**
     * Sets xmax of BoundingBox.
     *
     * @param xmax
     */
    public void setXmax(double xmax) {
        this.xmax = xmax;
    }

    /**
     * Returns ymin of BoundingBox.
     *
     * @return
     */
    public double getYmin() {
        return ymin;
    }

    /**
     * Sets ymin of BoundingBox.
     *
     * @param ymin
     */
    public void setYmin(double ymin) {
        this.ymin = ymin;
    }

    /**
     * Returns ymax of BoundingBox.
     *
     * @return
     */
    public double getYmax() {
        return ymax;
    }

    /**
     * Sets ymax of BoundingBox.
     *
     * @param ymax
     */
    public void setYmax(double ymax) {
        this.ymax = ymax;
    }

    /**
     * Returns zmin of BoundingBox.
     *
     * @return
     */
    public double getZmin() {
        return zmin;
    }

    /**
     * Sets zmin of BoundingBox.
     *
     * @param zmin
     */
    public void setZmin(double zmin) {
        this.zmin = zmin;
    }

    /**
     * Returns zmax of BoundingBox.
     *
     * @return
     */
    public double getZmax() {
        return zmax;
    }

    /**
     * Sets zmax of BoundingBox.
     *
     * @param zmax
     */
    public void setZmax(double zmax) {
        this.zmax = zmax;
    }

    /**
     * Returns the String value of teh BBox.
     */
    @Override
    public String toString() {
        return "[ SRID=" + SRID + ", " +
          NumberFormatUtil.dbltoString(xmin, 3) + " " +
          NumberFormatUtil.dbltoString(ymin, 3) + " " +
          NumberFormatUtil.dbltoString(zmin, 3) + ", " +
          NumberFormatUtil.dbltoString(xmax, 3) + " " +
          NumberFormatUtil.dbltoString(ymax, 3) + " " +
          NumberFormatUtil.dbltoString(zmax, 3) + " ]";
    }

    @Override
    public boolean equals(Object bbox) {
        if (bbox == this) return true;
        if (!(bbox instanceof BBox)) return false;

        BBox compareTo = (BBox) bbox;
        return this.xmin == compareTo.xmin &&
          this.ymin == compareTo.ymin &&
          this.zmin == compareTo.zmin &&
          this.xmax == compareTo.xmax &&
          this.ymax == compareTo.ymax &&
          this.zmax == compareTo.zmax;
    }

    private void longestSide() {

    }

    public void reshapeCube() {
        double lx = getWidthX();
        double ly = getWidthY();
        double lz = getWidthZ();

        // longest side
        double longestEdge = lx;
        String longestEdgeName = "x";
        if (ly > longestEdge) {
            longestEdge = ly;
            longestEdgeName = "y";
        }
        if (lz > longestEdge) {
            longestEdge = lz;
            longestEdgeName = "z";
        }

        // Fix Edges
        if (longestEdgeName == "x") {
            ymin = ymin - (longestEdge - ly);
            zmin = zmin - (longestEdge - lz);
        }

        if (longestEdgeName == "y") {
            xmin = xmin - (longestEdge - lx);
            zmin = zmin - (longestEdge - lz);
        }

        if (longestEdgeName == "z") {
            xmin = xmin - (longestEdge - lx);
            ymin = ymin - (longestEdge - ly);
        }
    }
}
