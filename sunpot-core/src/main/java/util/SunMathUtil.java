
package util;

import com.sun.javafx.geom.Vec3d;

/**
 * Utility Class for Math calculations
 */
public class SunMathUtil {

    /**
     * Constructor for SunMathUtils
     */
    public SunMathUtil() {

    }

    /**
     * Static method for calculating the normal vector of two given vectors
     *
     * @param vec1
     * @param vec2
     * @return
     */
    public static Vec3d getNormal(Vec3d vec1, Vec3d vec2) {
        Vec3d normal = new Vec3d();
        normal.x = vec1.y * vec2.z - vec1.z * vec2.y;
        normal.y = vec1.z * vec2.x - vec1.x * vec2.z;
        normal.z = vec1.x * vec2.y - vec1.y * vec2.x;
        return normal;
    }

    /**
     * Returns the reduction factor depending on the angle between the sun ray and
     * the surface (Wall, Roof). 1 means no reduction and an insolation angle of
     * 90 deg. 0 means full reduction an insolation angle of 0 deg.
     *
     * @param vec1
     * @param vec2
     * @return
     */
    public static double getReductionFactor(Vec3d vec1, Vec3d vec2) {
        double reductionFactor = 0.0;
        double numerator = vec1.x * vec2.x + vec1.y * vec2.y + vec1.z * vec2.z;
        double denominator1 = Math.sqrt(
          Math.pow(vec1.x, 2) + Math.pow(vec1.y, 2) + Math.pow(vec1.z, 2));
        double denominator2 = Math.sqrt(
          Math.pow(vec2.x, 2) + Math.pow(vec2.y, 2) + Math.pow(vec2.z, 2));
        reductionFactor = numerator / (denominator1 * denominator2);
        return reductionFactor;
    }
}
