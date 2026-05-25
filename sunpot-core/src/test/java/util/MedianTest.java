package util;

import org.junit.Assert;
import org.junit.Test;


public class MedianTest {
    // private members ----------------------------------------------------------
    // constructor --------------------------------------------------------------
    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
    @Test
    public void medianPreSortedTestUnevenArraySize() {
        double[] dbl = {0.1, 0.2, 0.3, 1, 4, 5, 6, 7.4, 9};
        Assert.assertEquals(4, Median.medianPreSorted(dbl), 0);
    }

    @Test
    public void medianPreSortedTestEvenArraySize() {
        double[] dbl = {0.1, 0.2, 0.3, 1, 4, 6, 7.4, 9};
        Assert.assertEquals((1. + 4) / 2, Median.medianPreSorted(dbl), 0);
    }

    @Test
    public void medianUnSortedTestUnevenArraySize() {
        double[] dbl = {7.4, 0.3, 1, 0.1, 0.2, 6, 9, 4, 5};
        Assert.assertEquals(4, Median.median(dbl), 0);
    }

    @Test
    public void medianUnSortedTestEvenArraySize() {
        double[] dbl = {0.2, 0.3, 0.1, 1, 7.4, 9, 4, 6};

        Assert.assertEquals((1. + 4) / 2, Median.median(dbl), 0);
    }
}
