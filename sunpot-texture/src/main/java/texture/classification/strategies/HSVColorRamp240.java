package texture.classification.strategies;

import texture.classification.Classification;
import texture.classification.ClassificationStrategy;
import texture.classification.context.ClassificationContext;
import texture.classification.context.DefaultClassificationContext;

import java.awt.*;

/**
 * Implementation of colorramp classification strategy.
 */
public class HSVColorRamp240 extends Classification
  implements ClassificationStrategy, Cloneable {

    private double lowerBound;
    private double upperBound;

    private DefaultClassificationContext context;

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        double delta = upperBound - lowerBound;

        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                rgb[y][x] = Color.HSBtoRGB(
                  (float) ((1.0f - (initPoints[y][x] / delta)) / 3 * 2), 1f,
                  1f);
            }
        }
        return rgb;
    }

    @Override
    public HSVColorRamp240 clone() {
        try {
            return (HSVColorRamp240) super.clone();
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
        this.lowerBound = context.getLowerBound();
        this.upperBound = context.getUpperBound();
    }

}
