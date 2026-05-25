package geometry.point;

import com.sun.javafx.geom.Vec3d;
import result.SunPotPointResultSet;

public class SurfacePoint {

    // private members ----------------------------------------------------------
    private int id, i, j;
    private int imax, jmax;
    private double x, y, z, area;
    private SunPotPointResultSet resultSet = new SunPotPointResultSet();

    // constructor --------------------------------------------------------------
    public SurfacePoint(int id, double x, double y, double z, double area) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.z = z;
        this.area = area;
    }

    // constructor --------------------------------------------------------------
    public SurfacePoint(int id, int i, int j, double x, double y, double z,
                        double area) {
        this.id = id;
        this.i = i;
        this.j = j;
        this.x = x;
        this.y = y;
        this.z = z;
        this.area = area;
    }

    // constructor --------------------------------------------------------------
    public SurfacePoint(int id, int i, int j, double x, double y, double z,
                        double area, int imax, int jmax) {
        this.id = id;
        this.i = i;
        this.j = j;
        this.x = x;
        this.y = y;
        this.z = z;
        this.area = area;
        this.imax = imax;
        this.jmax = jmax;
    }

    // TODO is this used?
    public SurfacePoint(int id, double x, double y, double z, double area,
                        SunPotPointResultSet pointResultSet) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.z = z;
        this.area = area;
        this.resultSet = pointResultSet;
    }

    // public methods -----------------------------------------------------------
    public Vec3d asVec3d() {
        return new Vec3d(this.x, this.y, this.z);
    }

    @Override
    public SurfacePoint clone() {
        SurfacePoint newSurfacePoint = new SurfacePoint(this.id, this.x, this.y,
          this.z, this.area);
        newSurfacePoint.setResultSet(this.resultSet.clone());
        return newSurfacePoint;
    }

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return String.format(
          "SurfacePoint [id=%s, x=%s, y=%s, z=%s, area=%s, resultSet=%s]", id, x,
          y, z, area, resultSet);
    }

    // getter -------------------------------------------------------------------
    public int getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public double getArea() {
        return area;
    }

    public int getI() {
        return i;
    }

    public int getJ() {
        return j;
    }

    public int getImax() {
        return imax;
    }

    public int getJmax() {
        return jmax;
    }

    public SunPotPointResultSet getResultSet() {
        return resultSet;
    }

    // setter -------------------------------------------------------------------
    public void setId(int id) {
        this.id = id;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public void setArea(double area) {
        this.area = area;
    }

    public void setI(int i) {
        this.i = i;
    }

    public void setJ(int j) {
        this.j = j;
    }

    public void setImax(int imax) {
        this.imax = imax;
    }

    public void setJmax(int jmax) {
        this.jmax = jmax;
    }

    public void setResultSet(SunPotPointResultSet resultSet) {
        this.resultSet = resultSet;
    }
}
