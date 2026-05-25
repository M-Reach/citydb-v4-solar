package texture.extrapolation;

public abstract class Extrapolation {

    /**
     * test if there are still no data values
     *
     * @param input
     * @param noDataValue
     * @return
     */
    public boolean isExtrapolated(double[][] input, double noDataValue) {
        boolean isExtrapolated = true;
        for (int i = 0; i < input.length; i++) {
            for (int j = 0; j < input[0].length; j++) {
                if (input[i][j] == noDataValue) {
                    isExtrapolated = false;
                    return isExtrapolated;
                }
            }
        }
        return isExtrapolated;
    }
}
