
package octree;

import com.sun.javafx.geom.Vec3d;
import geometry.BBox;
import geometry.ray.Ray;
import intersection.Triangle;
import util.NumberFormatUtil;

import java.util.ArrayList;
import java.util.List;

public class Octree {

    private int MAX_OBJECTS = 1000;
    private int MAX_LEVELS = 3;
    private int level;
    private List<Triangle> triangles;
    private BBox bbox;
    private Octree[] nodes;

    /**
     * Constructor.
     *
     * @param pLevel      initial level of node. Must be -1.
     * @param pBBox       BBox of total area.
     * @param MAX_OBJECTS number of maximum object per node.
     * @param MAX_LEVELS  depth of index tree.
     */
    public Octree(int pLevel, BBox pBBox, int MAX_OBJECTS, int MAX_LEVELS) {
        this.level = pLevel;
        this.triangles = new ArrayList<>();
        this.bbox = pBBox;
        this.nodes = new Octree[8];
        this.MAX_LEVELS = MAX_LEVELS;
        this.MAX_OBJECTS = MAX_OBJECTS;
    }

    /**
     * This function clears the whole Octree
     */
    public void clear() {
        triangles.clear();

        for (int i = 0; i < nodes.length; i++) {
            if (nodes[i] != null) {
                nodes[i].clear();
                nodes[i] = null;
            }
        }
    }

    /**
     * This function splits this Octree node into 4 further nodes.
     */
    private void split() {
        double subWidthX = (bbox.getWidthX() / 2);
        double subWidthY = (bbox.getWidthY() / 2);
        double subWidthZ = (bbox.getWidthZ() / 2);
        double xmin = bbox.getXmin();
        double xmax = bbox.getXmax();
        double ymin = bbox.getYmin();
        double ymax = bbox.getYmax();
        double zmin = bbox.getZmin();
        double zmax = bbox.getZmax();
        nodes[0] = new Octree(level + 1,
          new BBox(new Vec3d(xmin, ymin, zmin),
            new Vec3d(xmin + subWidthX, ymin + subWidthY, zmin + subWidthZ)),
          MAX_OBJECTS, MAX_LEVELS);
        nodes[1] = new Octree(level + 1,
          new BBox(new Vec3d(xmin + subWidthX, ymin, zmin),
            new Vec3d(xmax, ymin + subWidthY, zmin + subWidthZ)),
          MAX_OBJECTS, MAX_LEVELS);
        nodes[2] = new Octree(level + 1,
          new BBox(new Vec3d(xmin + subWidthX, ymin + subWidthY, zmin),
            new Vec3d(xmax, ymax, zmax)),
          MAX_OBJECTS, MAX_LEVELS);
        nodes[3] = new Octree(level + 1,
          new BBox(new Vec3d(xmin, ymin + subWidthY, zmin),
            new Vec3d(xmin + subWidthX, ymax, zmin + subWidthZ)),
          MAX_OBJECTS, MAX_LEVELS);

        nodes[4] = new Octree(level + 1,
          new BBox(new Vec3d(xmin, ymin, zmin + subWidthZ),
            new Vec3d(xmin + subWidthX, ymin + subWidthY, zmax)),
          MAX_OBJECTS, MAX_LEVELS);
        nodes[5] = new Octree(level + 1,
          new BBox(new Vec3d(xmin + subWidthX, ymin, zmin + subWidthZ),
            new Vec3d(xmax, ymin + subWidthY, zmax)),
          MAX_OBJECTS, MAX_LEVELS);
        nodes[6] = new Octree(level + 1,
          new BBox(
            new Vec3d(xmin + subWidthX, ymin + subWidthY, zmin + subWidthZ),
            new Vec3d(xmax, ymax, zmax)),
          MAX_OBJECTS, MAX_LEVELS);
        nodes[7] = new Octree(level + 1,
          new BBox(new Vec3d(xmin, ymin + subWidthY, zmin + subWidthZ),
            new Vec3d(xmin + subWidthX, ymax, zmax)),
          MAX_OBJECTS, MAX_LEVELS);
    }

    /**
     * Determines to which sectors of the Octree the triangle belongs. This test
     * returns an Array of possible Indexes of Sectors of the Octree.
     *
     * @param triangle
     * @return
     */
    private ArrayList<Integer> getIndex(Triangle triangle) {
        ArrayList<Integer> indexes = new ArrayList<>();
        BBox triangleBBox = triangle.getBbox();
        if (nodes[0] != null) {
            if (nodes[0].bbox.intersectsBBox(triangleBBox)) {
                indexes.add(0);
            }
            if (nodes[1].bbox.intersectsBBox(triangleBBox)) {
                indexes.add(1);
            }
            if (nodes[2].bbox.intersectsBBox(triangleBBox)) {
                indexes.add(2);
            }
            if (nodes[3].bbox.intersectsBBox(triangleBBox)) {
                indexes.add(3);
            }
            if (nodes[4].bbox.intersectsBBox(triangleBBox)) {
                indexes.add(4);
            }
            if (nodes[5].bbox.intersectsBBox(triangleBBox)) {
                indexes.add(5);
            }
            if (nodes[6].bbox.intersectsBBox(triangleBBox)) {
                indexes.add(6);
            }
            if (nodes[7].bbox.intersectsBBox(triangleBBox)) {
                indexes.add(7);
            }
        } else {
            indexes.add(-1);
        }

        return indexes;
    }

    public double lengthSmallestBox() {
        return bbox.getWidthX() / Math.pow(2d, MAX_LEVELS);
    }

    public String lbhSmallestBox() {
        double dx = bbox.getWidthX() / Math.pow(2d, MAX_LEVELS);
        double dy = bbox.getWidthY() / Math.pow(2d, MAX_LEVELS);
        double dz = bbox.getWidthZ() / Math.pow(2d, MAX_LEVELS);

        return NumberFormatUtil.roundndigit(dx, 2) + " x " + NumberFormatUtil.roundndigit(dy, 2) + " x " +
          NumberFormatUtil.roundndigit(dz, 2);
    }

    /**
     * Test for ray and Bouding Box intersection
     *
     * @param triangle
     * @return
     */
    private ArrayList<Integer> getIndexes(Ray ray) {
        ArrayList<Integer> indexes = new ArrayList<>();

        if (nodes[0] != null) {
            if (nodes[0].bbox.intersect(ray)) {
                indexes.add(0);
            }
            if (nodes[1].bbox.intersect(ray)) {
                indexes.add(1);
            }
            if (nodes[2].bbox.intersect(ray)) {
                indexes.add(2);
            }
            if (nodes[3].bbox.intersect(ray)) {
                indexes.add(3);
            }
            if (nodes[4].bbox.intersect(ray)) {
                indexes.add(4);
            }
            if (nodes[5].bbox.intersect(ray)) {
                indexes.add(5);
            }
            if (nodes[6].bbox.intersect(ray)) {
                indexes.add(6);
            }
            if (nodes[7].bbox.intersect(ray)) {
                indexes.add(7);
            }
        } else {
            indexes.add(-1);
        }

        return indexes;
    }

    /**
     * Insert the object into the octree. If the node exceeds the capacity, it
     * will split and add all objects to their corresponding nodes.
     */
    public void insert(Triangle triangle) throws Error {
        if (nodes[0] != null) {
            for (int index : getIndex(triangle)) {
                if (index != -1) {
                    nodes[index].insert(triangle);

                }
            }
            return;
        }

        triangles.add(triangle);

        if (triangles.size() > MAX_OBJECTS && level < MAX_LEVELS) {
            if (nodes[0] == null) {
                split();
            }

            int i = 0;
            while (i < triangles.size()) {

                for (int index : getIndex(triangles.get(i))) {
                    nodes[index].insert(triangles.get(i));
                }

                triangles.remove(i);

            }
        }
    }

    /**
     * Return all Triangles which could intersect with the ray
     *
     * @param returnObjects
     * @param ray
     * @return
     */
    public void retrieve(List<Triangle> returnedObjs, Ray ray) {

        if (nodes[0] != null) {
            ArrayList<Integer> indexes = getIndexes(ray);
            if (!indexes.isEmpty()) {
                for (int index : indexes) {
                    nodes[index].retrieve(returnedObjs, ray);

                }
            }
        }
        returnedObjs.addAll(triangles);
    }

    public int getMAX_OBJECTS() {
        return MAX_OBJECTS;
    }

    public void setMAX_OBJECTS(int MAX_OBJECTS) {
        this.MAX_OBJECTS = MAX_OBJECTS;
    }

    public int getMAX_LEVELS() {
        return MAX_LEVELS;
    }

    public void setMAX_LEVELS(int MAX_LEVELS) {
        this.MAX_LEVELS = MAX_LEVELS;
    }

    public BBox getBbox() {
        return bbox;
    }

    public void setBbox(BBox bbox) {
        this.bbox = bbox;
    }
}
