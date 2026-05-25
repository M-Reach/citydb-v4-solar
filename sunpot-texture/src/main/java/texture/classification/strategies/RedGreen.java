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

/**
 * Test for bordereffects
 */
public class RedGreen extends Classification
  implements ClassificationStrategy, Cloneable {

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                if (initPoints[y][x] > 70) {
                    rgb[y][x] = 16711680;
                } else {
                    rgb[y][x] = 65280;
                }

            }
        }
        return rgb;
    }

    @Override
    public RedGreen clone() {
        try {
            return (RedGreen) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }
    }

    @Override
    public void setClassificationContext(ClassificationContext context) {
    }

}
