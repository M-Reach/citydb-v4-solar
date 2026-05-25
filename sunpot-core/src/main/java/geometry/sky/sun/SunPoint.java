package geometry.sky.sun;

import geometry.sky.SkyPoint;

// TODO change header
public class SunPoint extends SkyPoint {

    // private members ----------------------------------------------------------
    private double optPathLength;
    private double directRad;
    private double diffuseRad;
    private double directRadHoriz;
    private double diffuseRadHoriz;
    private int month;

    // constructor --------------------------------------------------------------

    /**
     * @param id              unique id for each sun point
     * @param x               sun point coordinates x
     * @param y               sun point coordinates y
     * @param z               sun point coordinates z
     * @param azimut          orientation of sun point to north
     * @param zenit           zenit angle of sun point
     * @param optPathLength   optical path length m
     * @param directRad       direct radiation
     * @param diffuseRad      diffuse radiation
     * @param directRadHoriz  direct radiation on horizontal surface
     * @param diffuseRadHoriz direct radiation on horizontal surface
     * @param month           month
     */
    public SunPoint(int id, double x, double y, double z, double azimut,
                    double zenit, double optPathLength, double directRad, double diffuseRad,
                    double directRadHoriz, double diffuseRadHoriz, int month) {
        super(id, x, y, z, azimut, zenit);

        this.optPathLength = optPathLength;
        this.directRad = directRad;
        this.diffuseRad = diffuseRad;
        this.directRadHoriz = directRadHoriz;
        this.diffuseRadHoriz = diffuseRadHoriz;
        this.month = month;
    }

    // public methods -----------------------------------------------------------
    @Override
    public String toString() {
        return String.format(
          "SunPoint [id=%s, x=%s, y=%s, z=%s, azimut=%s, zenit=%s, month=%s, optPathLength=%s, directRad=%s, diffuseRad=%s, directRadHoriz=%s, diffuseRadHoriz=%s, asVec3d()=%s]",
          super.getId(), super.getX(), super.getY(), super.getZ(),
          super.getAzimut(), super.getZenit(), month, optPathLength, directRad,
          diffuseRad, directRadHoriz, diffuseRadHoriz, asVec3d());
    }

    // getter -------------------------------------------------------------------
    public double getDirectRad() {
        return directRad;
    }

    public double getDiffuseRad() {
        return diffuseRad;
    }

    public double getDirectRadHoriz() {
        return directRadHoriz;
    }

    public double getDiffuseRadHoriz() {
        return diffuseRadHoriz;
    }

    public int getMonth() {
        return month;
    }

    // setter -------------------------------------------------------------------
    public void setDirectRad(double directRad) {
        this.directRad = directRad;
    }

    public void setDiffuseRad(double diffuseRad) {
        this.diffuseRad = diffuseRad;
    }

    public void setDirectRadHoriz(double directRadHoriz) {
        this.directRadHoriz = directRadHoriz;
    }

    public void setDiffuseRadHoriz(double diffuseRadHoriz) {
        this.diffuseRadHoriz = diffuseRadHoriz;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public double getOptPathLength() {
        return optPathLength;
    }

    public void setOptPathLength(double optPathLength) {
        this.optPathLength = optPathLength;
    }
}
