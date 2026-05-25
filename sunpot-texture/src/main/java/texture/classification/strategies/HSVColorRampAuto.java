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
package texture.classification.strategies;

import texture.classification.Classification;
import texture.classification.ClassificationStrategy;
import texture.classification.context.ClassificationContext;

import java.awt.*;
import java.util.Arrays;

/**
 * Implementation of colorramp classification strategy.
 */
public class HSVColorRampAuto extends Classification
  implements ClassificationStrategy, Cloneable {

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        double delta = getDelta(initPoints);
        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                rgb[y][x] = Color.HSBtoRGB(
                  (float) ((1.0f - (initPoints[y][x] / delta)) / 3), 1f, 1f);
            }
        }
        return rgb;
    }

    /**
     * Returns the delta value of min and max value of a given matrix[][].
     *
     * @param points
     * @return
     */
    private double getDelta(double[][] points) {
        double delta = 0.0;
        int i = 0;
        double[] singelArray = new double[points.length * points[0].length];
        for (int u = 0; u < points.length; u++) {
            for (int k = 0; k < points[0].length; k++) {
                singelArray[i] = points[u][k];
                i++;
            }
        }
        Arrays.sort(singelArray);
        delta = singelArray[singelArray.length - 1] - singelArray[0];

        return delta;
    }

    @Override
    public HSVColorRampAuto clone() {
        try {
            return (HSVColorRampAuto) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }
    }

    @Override
    public void setClassificationContext(ClassificationContext context) {
    }

}
