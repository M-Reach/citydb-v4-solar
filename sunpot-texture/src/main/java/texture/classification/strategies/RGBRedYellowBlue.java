package texture.classification.strategies;

import texture.classification.Classification;
import texture.classification.ClassificationStrategy;
import texture.classification.context.ClassificationContext;
import texture.classification.context.DefaultClassificationContext;
import util.log.SunPotLogger;

import java.awt.*;

public class RGBRedYellowBlue extends Classification
  implements ClassificationStrategy, Cloneable {

    DefaultClassificationContext context;
    private double lowerBound;
    private double upperBound;
    private double delta;

    @Override
    public int[][] colorRamp(double[][] initPoints) {

        int[][] rgb = new int[initPoints.length][initPoints[0].length];
        for (int y = 0; y < initPoints.length; y++) {
            for (int x = 0; x < initPoints[0].length; x++) {
                rgb[y][x] = getRGBIntValue(initPoints[y][x]);
            }
        }

        return rgb;
    }

    @Override
    public void setClassificationContext(ClassificationContext context) {
        this.context = (DefaultClassificationContext) context;
        init();
    }

    private void init() {
        this.lowerBound = context.getLowerBound();
        this.upperBound = context.getUpperBound();
        this.delta = upperBound - lowerBound;
    }

    @Override
    public RGBRedYellowBlue clone() {
        try {
            return (RGBRedYellowBlue) super.clone();
        } catch (CloneNotSupportedException e) {
            SunPotLogger.getInstance().warn("Cloning error: (texture.classification.strategies.RGBRedYellowBlue:50)");
            throw new InternalError();
        }
    }

    private double getValuePercentage(double value) {
        return 1 - ((value - lowerBound) / delta);
    }

    private int getRGBIntValue(double value) {

        float r;
        float g;
        float b;

        value = getValuePercentage(value);

        if (value <= 0.5) {

            r = 1.0f;
            g = 2.0f * (float) value;
            b = 0.0f;

            return new Color(r, g, b).getRGB();
        } else {

            r = 0.0f;
            g = -2.0f * (float) value + 2.0f;
            b = 1.0f;

            return new Color(r, g, b).getRGB();
        }
    }
}
