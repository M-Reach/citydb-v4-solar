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
import texture.classification.context.DefaultClassificationContext;
import texture.datatypes.ColorClass;

import java.util.List;

/**
 * This is the default classification strategy. Make sure that the colorCLasses
 * list is filled from outside.
 */
public class DefaultClassification extends Classification
  implements ClassificationStrategy {

    DefaultClassificationContext context;

    List<ColorClass> colorClasses;

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                for (ColorClass colorClass : colorClasses) {
                    if (initPoints[y][x] < colorClass.getUpperBound()
                      && initPoints[y][x] >= colorClass.getLowerBound()) {
                        rgb[y][x] = colorClass.getColor().getRGB();
                        break;
                    }
                }
            }
        }
        return rgb;
    }

    @Override
    public DefaultClassification clone() {
        try {
            return (DefaultClassification) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }
    }

    @Override
    public void setClassificationContext(ClassificationContext context) {
        this.context = (DefaultClassificationContext) context;
        this.init();
    }

    private void init() {
        this.colorClasses = context.getColorClasses();
    }
}
