package intersection;

import com.sun.javafx.geom.Vec3d;
import config.ShadowingFeatureType;
import geometry.BBox;

/**
 * in this class all intersection geometries (objects, which are important for
 * shadowing effects and need to be tested for intersection with rays) all
 * triangled building surfaces and triangles, which represent vegetation and the
 * ground are saved in this class the coordinates (x,y,z) of each triangle edge
 * are stored in a vector (Vec3d)
 */
// TODO Triangle vertex or triangle edge?

public class Triangle implements Cloneable {

    // private fields -----------------------------------------------------------
    private int surface_id;   // LOD2_Multisurface_id
    private Vec3d vertex0, vertex1, vertex2; // vertices of a triangle
    private BBox bbox;
    private ShadowingFeatureType type;

    public Triangle() {
    }

    // constructor --------------------------------------------------------------
    public Triangle(int surface_id, Vec3d vertex0, Vec3d vertex1, Vec3d vertex2) {
        this.setSurface_id(surface_id);
        this.vertex0 = vertex0;
        this.vertex1 = vertex1;
        this.vertex2 = vertex2;
        bbox = new BBox(this);
    }

    public Triangle(int surface_id, Vec3d vertex0, Vec3d vertex1, Vec3d vertex2,
                    ShadowingFeatureType type) {
        this.surface_id = surface_id;
        this.vertex0 = vertex0;
        this.vertex1 = vertex1;
        this.vertex2 = vertex2;
        this.type = type;
        bbox = new BBox(this);
    }

    // public methods -----------------------------------------------------------
    @Override
    public Triangle clone() {
        Vec3d v0 = new Vec3d(vertex0);
        Vec3d v1 = new Vec3d(vertex1);
        Vec3d v2 = new Vec3d(vertex2);
        return new Triangle(this.surface_id, v0, v1, v2);
    }

    @Override
    public String toString() {
        return "Triangle [surface_id=" + surface_id + ", vertex0=" + vertex0
          + ", vertex1=" + vertex1 + ", vertex2=" + vertex2 + "]";
    }

    public Vec3d normal() {
        // compute 2 adjacent edges of triangle
        Vec3d s0 = new Vec3d();
        Vec3d s1 = new Vec3d();

        s0.sub(vertex1, vertex0);
        s1.sub(vertex2, vertex0);

        Vec3d normal = new Vec3d();
        normal.cross(s0, s1);
        return normal;
    }

    // getter -------------------------------------------------------------------
    public int getSurface_id() {
        return surface_id;
    }

    public Vec3d getVertex0() {
        return vertex0;
    }

    public Vec3d getVertex1() {
        return vertex1;
    }

    public Vec3d getVertex2() {
        return vertex2;
    }

    public BBox getBbox() {
        return bbox;
    }

    public ShadowingFeatureType getType() {
        return type;
    }

    // setter -------------------------------------------------------------------
    public void setSurface_id(int surface_id) {
        this.surface_id = surface_id;
    }

    public void setVertex0(Vec3d vertex0) {
        this.vertex0 = vertex0;
    }

    public void setVertex1(Vec3d vertex1) {
        this.vertex1 = vertex1;
    }

    public void setVertex2(Vec3d vertex2) {
        this.vertex2 = vertex2;
    }

    public void setType(ShadowingFeatureType type) {
        this.type = type;
    }
}
