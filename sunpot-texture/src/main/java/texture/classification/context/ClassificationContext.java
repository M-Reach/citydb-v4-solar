package texture.classification.context;

public abstract class ClassificationContext {

    private double totallowerBound;
    private double totalUpperBound;
    private double numberOfClasses;

    public double getTotallowerBound() {
        return totallowerBound;
    }

    public double getTotalUpperBound() {
        return totalUpperBound;
    }

    public double getNumberOfClasses() {
        return numberOfClasses;
    }

    public void setTotallowerBound(double totallowerBound) {
        this.totallowerBound = totallowerBound;
    }

    public void setTotalUpperBound(double totalUpperBound) {
        this.totalUpperBound = totalUpperBound;
    }

    public void setNumberOfClasses(double numberOfClasses) {
        this.numberOfClasses = numberOfClasses;
    }

}
