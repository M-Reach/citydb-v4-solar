/*******************************************************************************
 * IMPORTANT NOTICE: This software is neither free nor Open Source.
 * It has been privately developed and implemented by 
 * @author Bruno Willenborg, <a href=mailto:bruno.willenborg@gmx.de>bruno.willenborg@gmx.de</a>
 * @author Maximilian Sindram, <a href=mailto:master@geotrend.de>master@geotrend.de</a>
 * @author Thomas H. Kolbe, <a href=mailto:tk@acm.org>tk@acm.org</a>
 *
 * The full copyright 2015-2018 of this software is with the authors. 
 * Usage and extension of the software is allowed to licensed users only.
 *
 * The implementation is based on concepts and findings developed
 * at the Chair of Geoinformatics, Technical University of Munich (TUM),
 * all of which have been published in articles and technical reports.
 *******************************************************************************/
package texture.interpolation;

public abstract class Interpolation {

    /**
     * return a bloated array.
     *
     * @param newi
     * @param newj
     * @return
     */
    public double[][] bloatPointIJArray(int newi, int newj) {
        return new double[newj][newi];
    }

    /**
     * Return instance of <code>double[][]</code> with doubled size of input array
     * minus 1.
     *
     * @param newi
     * @param newj
     * @return
     */
    public double[][] bloatPointIJArrayInner(int newi, int newj) {
        return new double[newj - 1][newi - 1];
    }

    /**
     * Return instance of <code>double[][]</code> with doubled size of input array
     * plus 1.
     *
     * @param newi
     * @param newj
     * @return
     */
    public double[][] bloatPointIJArrayOuter(int newi, int newj) {
        return new double[newj + 1][newi + 1];
    }

}
