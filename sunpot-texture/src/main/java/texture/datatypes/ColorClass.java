package texture.datatypes;

import java.awt.*;

public class ColorClass {

    private double lowerBound;
    private double upperBound;
    private Color color;

    public ColorClass(double lowerBound, double upperBound, Color color) {
        super();
        this.lowerBound = lowerBound;
        this.upperBound = upperBound;
        this.color = color;
    }

    public double getLowerBound() {
        return lowerBound;
    }

    public double getUpperBound() {
        return upperBound;
    }

    public Color getColor() {
        return color;
    }

    public void setLowerBound(double lowerBound) {
        this.lowerBound = lowerBound;
    }

    public void setUpperBound(double upperBound) {
        this.upperBound = upperBound;
    }

    public void setColor(Color color) {
        this.color = color;
    }

}
