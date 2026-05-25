package texture.extrapolation;

import texture.extrapolation.context.ExtrapolationContext;

public interface ExtrapolationStrategy {

    double[][] extrapolate(double[][] initialPoints, double zeroValue);

    void setExtrapolationContext(ExtrapolationContext context);

    default ExtrapolationStrategy clone() {
        return this.clone();
    }
}
