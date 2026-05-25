package geometry.sky;

import com.sun.javafx.geom.Vec3d;

public abstract class SkyPoint {

    // private fields -----------------------------------------------------------
    private int id;
    private double x, y, z;
    private double azimut, zenit;

    // constructor --------------------------------------------------------------
    public SkyPoint(int id, double x, double y, double z, double azimut,
                    double zenit) {
        super();
        this.id = id;
        this.x = x;
        this.y = y;
        this.z = z;
        this.azimut = azimut;
        this.zenit = zenit;
    }

    // public methods -----------------------------------------------------------
    public Vec3d asVec3d() {
        return new Vec3d(this.x, this.y, this.z);
    }

    @Override
    public String toString() {
        return String.format(
          "SkyPoint [id=%s, x=%s, y=%s, z=%s, azimut=%s, zenit=%s]", id, x, y, z,
          azimut, zenit);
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

    public double getAzimut() {
        return azimut;
    }

    public double getZenit() {
        return zenit;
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

    public void setAzimut(double azimut) {
        this.azimut = azimut;
    }

    public void setZenit(double zenit) {
        this.zenit = zenit;
    }

    // class methods ------------------------------------------------------------
    // private methods ----------------------------------------------------------
}
