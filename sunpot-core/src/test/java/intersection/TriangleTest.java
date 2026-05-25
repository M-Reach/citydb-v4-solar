package intersection;

import com.sun.javafx.geom.Vec3d;
import org.junit.Test;


public class TriangleTest {

    @Test
    public void normalTest() {

        // vertices
        Vec3d v0 = new Vec3d(0, 1, 0);
        Vec3d v1 = new Vec3d(1, 1, 1);
        Vec3d v2 = new Vec3d(2, 1, 0);

        // t0, RHR
        Triangle t0 = new Triangle(1, v0, v1, v2);
        System.out.println(t0);

        // t1, RHR opposite
        Triangle t1 = new Triangle(1, v2, v1, v0);
        System.out.println(t1);

        System.out.println(t0.normal());
        System.out.println(t1.normal());

    }

    // private fields -----------------------------------------------------------
    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
