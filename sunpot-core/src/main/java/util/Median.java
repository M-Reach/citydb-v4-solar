package util;

import java.util.Arrays;


public class Median {
    // private members ----------------------------------------------------------
    // constructor --------------------------------------------------------------
    private Median() {
    }

    // class methods ------------------------------------------------------------

    /**
     * Computes the median of a given <b>sorted</b> double array. If the array is
     * not sorted, this method will fail!
     *
     * @param sortedDoubleArray <code>double[]</code>. The array MUST be sorted!
     * @return median of given sample
     */
    public static double medianPreSorted(double[] sortedDoubleArray) {
        int middle = sortedDoubleArray.length / 2;
        if (sortedDoubleArray.length % 2 == 1) {
            return sortedDoubleArray[middle];
        } else {
            return (sortedDoubleArray[middle - 1] + sortedDoubleArray[middle])
              / 2.0;
        }
    }

    /**
     * Computes the median of a given double array. The array is sorted before
     * median calculation. Use <code>medianPreSorted(double[])</code> method if
     * the array is already sorted.
     *
     * @param doubleArray <code>double[]</code>.
     * @return median of given sample
     */
    public static double median(double[] doubleArray) {
        Arrays.sort(doubleArray);
        int middle = doubleArray.length / 2;
        if (doubleArray.length % 2 == 1) {
            return doubleArray[middle];
        } else {
            return (doubleArray[middle - 1] + doubleArray[middle]) / 2.0;
        }
    }

    // public methods -----------------------------------------------------------
    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------
    // setter -------------------------------------------------------------------
}
