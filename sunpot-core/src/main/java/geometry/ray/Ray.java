package geometry.ray;

import com.sun.javafx.geom.Vec3d;
import geometry.point.SurfacePoint;
import geometry.sky.SkyPoint;

import static java.lang.Math.cos;
import static java.lang.Math.sin;

public class Ray {

    // private fields -----------------------------------------------------------
    private SurfacePoint surfacePoint;
    private SkyPoint skyPoint;

    // constructor --------------------------------------------------------------
    public Ray(SurfacePoint surfacePoint, SkyPoint skyPoint) {
        this.surfacePoint = surfacePoint;
        this.skyPoint = skyPoint;
    }

    // public methods -----------------------------------------------------------
    public Vec3d normalizedDirection() {
        return normalizedDirection(this.surfacePoint.asVec3d(),
          this.skyPoint.asVec3d());
    }

    public Vec3d origin() {
        return this.surfacePoint.asVec3d();
    }

    public Vec3d target() {
        return this.skyPoint.asVec3d();
    }

    @Override
    public String toString() {
        return String.format(
          "Ray [surfacePoint=%s, skyPoint=%s, origin()=%s, target()=%s, normalizedDirection()=%s]",
          surfacePoint, skyPoint, origin(), target(), normalizedDirection());
    }

    // class methods ------------------------------------------------------------

    /**
     * Calculates the normalized direction of the vector from origin to target.
     *
     * @param origin <code>Vec3d</code> of origin point
     * @param target <code>V3c3d</code> of target point
     * @return normalized <code>Vec3d</code> of vector from origin to target
     */
    public static Vec3d normalizedDirection(Vec3d origin, Vec3d target) {
        Vec3d diff = new Vec3d();
        diff.sub(target, origin);
        diff.normalize();
        return diff;
    }

    /**
     * calculate normalized vector based on two points/ xyz coordinates
     *
     * @param fx x coordinate of origin point
     * @param fy y coordinate of origin point
     * @param fz z coordinate of origin point
     * @param sx x coordinate of target point
     * @param sy y coordinate of target point
     * @param sz z coordinate of target point
     * @return
     */
    public static Vec3d normalizedDirection(double fx, double fy, double fz,
                                            double sx, double sy, double sz) {
        double diffX = sx - fx;
        double diffY = sy - fy;
        double diffZ = sz - fz;
        double abs = Math.abs(diffX + diffY + diffZ);
        Vec3d normalizedVector = new Vec3d(diffX / abs, diffY / abs, diffZ / abs);
        return normalizedVector;
    }

    /**
     * computes angle of incidence => how much energy is irradiated on point
     *
     * @param surf_azimut azimut angle of building point
     * @param surf_zenit  zenit angle of building point
     * @param sky_azimut  azimut angle of sun point
     * @param sky_zenit   zenit angle of sun point
     * @return cos(angle of incidence)
     */
    public static double incidenceAngle(double surf_azimut, double surf_zenit,
                                        double sky_azimut, double sky_zenit) {
        return cos(sky_zenit) * cos(surf_zenit) + sin(sky_zenit)
          * sin(surf_zenit) * cos(sky_azimut - surf_azimut);
    }

    // public double incidenceAngle() {
    // return cos( skyPoint.getZenit() ) * cos( surfacePoint.getZenit() )
    // + sin( skyPoint.getZenit() ) * sin( surfacePoint.getZenit() )
    // * cos( skyPoint.getAzimut() - surfacePoint.getAzimut() );
    // }

    // public double directRad() {
    // return ( (SunPoint) skyPoint ).getDirectRad() * incidenceAngle()
    // * surfacePoint.getArea();
    // }
    //
    // public double diffuseRadWeight() {
    // return ( (HemispherePoint) skyPoint ).getWeightdiff() * incidenceAngle()
    // * surfacePoint.getArea();
    // }

    // getter -------------------------------------------------------------------
    public SurfacePoint getSurfacePoint() {
        return surfacePoint;
    }

    public SkyPoint getSkyPoint() {
        return skyPoint;
    }

    public void setSurfacePoint(SurfacePoint surfacePoint) {
        // setter
        // -------------------------------------------------------------------
        this.surfacePoint = surfacePoint;
    }

    public void setSkyPoint(SkyPoint skyPoint) {
        this.skyPoint = skyPoint;
    }
}
