package geometry;

import com.sun.javafx.geom.Vec3d;
import org.junit.Assert;
import org.junit.Test;

public class BboxTest {

    @Test
    public void equalsTest() {

        BBox b1 = new BBox(new Vec3d(1, 1, 1), new Vec3d(1, 1, 1));
        BBox b2 = new BBox(new Vec3d(1, 1, 1), new Vec3d(1, 1, 1));
        BBox b3 = b1;

        Assert.assertTrue("BBoxes not equal", b1.equals(b2));
        Assert.assertFalse("BBox equal to null", b1.equals(null));
        Assert.assertTrue("BBox obejcts should match but don't.", b1.equals(b3));
    }

    @Test
    public void toStingTest() {

        BBox b1 = new BBox(new Vec3d(1, 1, 1), new Vec3d(1, 1, 1));
        BBox b2 = new BBox();
        b2.setXmin(-123.2);
        b2.setYmin(123.345);
        b2.setXmax(7777.34534535345);
        b2.setYmax(12345.234234656353);
        System.out.println(b1);
        System.out.println(b2);
    }

    @Test
    public void DoubleTest() {

        double dbl = Double.NEGATIVE_INFINITY;

        System.out.println(dbl == Double.NEGATIVE_INFINITY);

    }

    @Test
    public void reshapeCubeTest() {

//        BBox b1 = new BBox(new Vec3d(0, 0, 0), new Vec3d(100, 50, 10));
//        System.out.println(b1);
//        System.out.println("l x = " + bs1.getWidthY() + " lx = " + b1.getWidthY() + " lz = " + b1.getWidthZ());
//        b1.reshapeCube();
//        System.out.println(b1);
//        System.out.println("lx = " + b1.getWidthX() + " ly = " + b1.getWidthY() + " lz = " + b1.getWidthZ());

        BBox b1 = new BBox(new Vec3d(-10, -200, -5), new Vec3d(1, -10, -2));
        System.out.println("lx = " + b1.getWidthX() + " ly = " + b1.getWidthY() + " lz = " + b1.getWidthZ());
        System.out.println(b1);
        b1.reshapeCube();
        System.out.println("lx = " + b1.getWidthX() + " ly = " + b1.getWidthY() + " lz = " + b1.getWidthZ());
        System.out.println(b1);

        Assert.assertEquals(190, b1.getWidthX(), .1);
        Assert.assertEquals(190, b1.getWidthY(), .1);
        Assert.assertEquals(190, b1.getWidthZ(), .1);
    }
}
