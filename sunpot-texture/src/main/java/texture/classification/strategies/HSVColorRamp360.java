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
import texture.classification.context.HSVColorRampContext;

import java.awt.*;

/**
 * Implementation of colorramp classification strategy. Uses the whole color
 * spectrum.
 */
public class HSVColorRamp360 extends Classification
  implements ClassificationStrategy, Cloneable {

    private double lowerBound;
    private double upperBound;

    HSVColorRampContext context;

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        double delta = upperBound - lowerBound;

        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                rgb[y][x] = Color.HSBtoRGB(
                  (float) ((1.0f - (initPoints[y][x] / delta))), 1f, 1f);
            }
        }
        return rgb;
    }

    @Override
    public HSVColorRamp360 clone() {
        try {
            return (HSVColorRamp360) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }
    }

    public double getLowerBound() {
        return lowerBound;
    }

    public double getUpperBound() {
        return upperBound;
    }

    public void setLowerBound(int lowerBound) {
        this.lowerBound = lowerBound;
    }

    public void setUpperBound(int upperBound) {
        this.upperBound = upperBound;
    }

    @Override
    public void setClassificationContext(ClassificationContext context) {
        this.context = (HSVColorRampContext) context;
        this.init();
    }

    private void init() {
        this.lowerBound = context.getLowerBound();
        this.upperBound = context.getUpperBound();
    }

}
