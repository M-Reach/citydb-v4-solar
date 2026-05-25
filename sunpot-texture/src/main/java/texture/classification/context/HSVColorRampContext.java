package texture.classification.context;

public class HSVColorRampContext extends ClassificationContext {

    private double lowerBound;
    private double upperBound;

    public double getLowerBound() {
        return lowerBound;
    }

    public double getUpperBound() {
        return upperBound;
    }

    public void setLowerBound(double lowerBound) {
        this.lowerBound = lowerBound;
    }

    public void setUpperBound(double upperBound) {
        this.upperBound = upperBound;
    }

}
