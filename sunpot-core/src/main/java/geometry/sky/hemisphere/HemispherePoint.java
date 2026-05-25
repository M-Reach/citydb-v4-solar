package geometry.sky.hemisphere;

import geometry.sky.SkyPoint;

public class HemispherePoint extends SkyPoint {

    // private members ----------------------------------------------------------
    private double area;
    private double weightdiff;

    // constructor --------------------------------------------------------------

    /**
     * @param id         unique hemisphere point id
     * @param x          coordinates
     * @param y          coordinates
     * @param z          coordinates
     * @param area       proportion of complete hemisphere area (%)
     * @param azimut     azimut angle of hemisphere point (orientation)
     * @param zenit      zenit angle of hemisphere point
     * @param weightdiff proportion of diffuse radiation sent out from the hemisphere
     *                   point, dependent on zenit angle (sum of weightDiff of all
     *                   hemisphere points = 1 (100%))
     */
    public HemispherePoint(int id, double x, double y, double z, double area,
                           double azimut, double zenit, double weightdiff) {
        super(id, x, y, z, azimut, zenit);
        this.area = area;
        this.weightdiff = weightdiff;
    }

    // public methods -----------------------------------------------------------
    @Override
    public String toString() {
        return String.format(
          "HemispherePoint [id=%s, x=%s, y=%s, z=%s, azimut=%s, zenit=%s, area=%s, weightdiff=%s, asVec3d()=%s]",
          super.getId(), super.getX(), super.getY(), super.getZ(),
          super.getAzimut(), super.getZenit(), area, weightdiff, asVec3d());
    }

    // getters ------------------------------------------------------------------
    public double getArea() {
        return area;
    }

    public double getWeightdiff() {
        return weightdiff;
    }

    // setter -------------------------------------------------------------------
    public void setArea(double area) {
        this.area = area;
    }

    public void setWeightdiff(double weightdiff) {
        this.weightdiff = weightdiff;
    }
}
