package texture.extrapolation.strategies;

import texture.extrapolation.Extrapolation;
import texture.extrapolation.ExtrapolationStrategy;
import texture.extrapolation.context.ExtrapolationContext;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class DefaultExtrapolation extends Extrapolation
  implements ExtrapolationStrategy, Cloneable {

    @Override
    public double[][] extrapolate(double[][] initialPoints, double zeroValue) {
        double[][] inter = new double[initialPoints.length][initialPoints[0].length];
        for (int a = 0; a < initialPoints.length; a++) {
            for (int b = 0; b < initialPoints[0].length; b++) {
                inter[a][b] = initialPoints[a][b];
            }
        }

        while (!isExtrapolated(initialPoints, -9999.0)) {

            for (int y = 0; y < initialPoints.length; y++) {
                for (int x = 0; x < initialPoints[0].length; x++) {

                    if (initialPoints[y][x] == zeroValue) {
                        ArrayList<Double> values = new ArrayList<>();
                        for (int i = -1; i < 2; i++) {
                            for (int j = -1; j < 2; j++) {
                                try {
                                    if (initialPoints[y + i][x + j] != zeroValue) {
                                        values.add(initialPoints[y + i][x + j]);
                                    }
                                } catch (ArrayIndexOutOfBoundsException e) {
                                }
                            }
                        }
                        if (!values.isEmpty()) {
                            inter[y][x] = values.stream()
                              .collect(Collectors.averagingDouble(d -> d));
                        }
                    }
                }
            }
            initialPoints = inter;

        }
        return initialPoints;
    }

    @Override
    public DefaultExtrapolation clone() {

        try {
            return (DefaultExtrapolation) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError();
        }

    }

    @Override
    public void setExtrapolationContext(ExtrapolationContext context) {
    }

}
