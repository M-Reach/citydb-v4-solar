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
package texture.interpolation.strategies;

import texture.interpolation.Interpolation;
import texture.interpolation.InterpolationStrategy;
import texture.interpolation.context.BilinearInterpolationContext;
import texture.interpolation.context.InterpolationContext;
import util.log.SunPotLogger;

/**
 * This class is implementing the bilinear interpolation method.
 */
public class BilinearInterpolation extends Interpolation
  implements InterpolationStrategy, Cloneable {

    private BilinearInterpolationContext context;
    private int iterations;

    @Override
    public double[][] interpolate(double[][] initialPoints) {

        int currentStep = 0;
        while (currentStep < iterations) {
            // Array to store the current interpolation resuts.

            double[][] currentpoints = bloatPointIJArrayOuter(
              2 * initialPoints[0].length, 2 * initialPoints.length);

            // set initial values from previous iteration step
            for (int y = 0; y < initialPoints.length; y++) {
                for (int x = 0; x < initialPoints[0].length; x++) {
                    currentpoints[y * 2 + 1][x * 2 + 1] = initialPoints[y][x];
                }
            }

            // this part handles the 4 boarder points
            currentpoints[0][0] = initialPoints[0][0];
            currentpoints[0][currentpoints[0].length
              - 1] = initialPoints[0][initialPoints[0].length - 1];
            currentpoints[currentpoints.length
              - 1][0] = initialPoints[initialPoints.length - 1][0];
            currentpoints[currentpoints.length - 1][currentpoints[0].length
              - 1] = initialPoints[initialPoints.length - 1][initialPoints[0].length
              - 1];

            // what is done in this part???
            for (int j = 0; j < initialPoints.length; j++) {
                for (int i = 0; i < initialPoints[0].length; i++) {

                    // for all j
                    if (i < initialPoints[0].length - 1) {
                        currentpoints[j * 2 + 1][i * 2
                          + 2] = (initialPoints[j][i] + initialPoints[j][i + 1]) / 2.0;
                    }

                    // for all i
                    if (j < initialPoints.length - 1) {
                        currentpoints[j * 2 + 2][i * 2
                          + 1] = (initialPoints[j][i] + initialPoints[j + 1][i]) / 2.0;
                    }

                    if ((i < initialPoints[0].length - 1)
                      && (j < initialPoints.length - 1)) {
                        currentpoints[j * 2 + 2][i * 2
                          + 2] = (initialPoints[j][i] + initialPoints[j][i + 1]
                          + initialPoints[j + 1][i] + initialPoints[j + 1][i + 1])
                          / 4.0;
                    }
                }
            }

            for (int j = 1; j < currentpoints.length - 1; j++) {
                currentpoints[j][0] = currentpoints[j][1];
                currentpoints[j][currentpoints[0].length
                  - 1] = currentpoints[j][currentpoints[0].length - 2];

            }

            for (int i = 1; i < currentpoints[0].length - 1; i++) {
                currentpoints[0][i] = currentpoints[1][i];
                currentpoints[currentpoints.length
                  - 1][i] = currentpoints[currentpoints.length - 2][i];
            }

            // Set new initialPoints to currentPoints for next iteration step
            initialPoints = currentpoints;
            currentStep++;
        }
        return initialPoints;
    }

    @Override
    public BilinearInterpolation clone() {
        try {
            return (BilinearInterpolation) super.clone();
        } catch (CloneNotSupportedException e) {
            SunPotLogger.getInstance().warn("Cloning error: (texture.interpolation.strategies.BilinearInterpolation:110)");
            throw new InternalError();
        }
    }

    @Override
    public void setInterpolationContext(InterpolationContext context) {
        this.context = (BilinearInterpolationContext) context;
        this.init();
    }

    private void init() {
        this.iterations = context.getIterations();
    }
}
