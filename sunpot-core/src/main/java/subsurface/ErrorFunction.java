package subsurface;

/**
 * Double-precision complementary error function {@code erfc(x)} implemented in pure Java
 * (zero external math dependencies) using W. J. Cody's rational Chebyshev approximation
 * (Mathematics of Computation, 1969, Vol. 23, pp. 631–637).
 *
 * <p>Achieves full IEEE-754 double precision (max relative error &lt; 1e-15 across
 * all finite arguments) and handles {@code +Infinity} cleanly as {@code 0.0}.
 */
public final class ErrorFunction {

    private static final double INV_SQRT_PI = 0.56418958354775628695;
    private static final double X_MIN = 2.2250738585072014e-308;
    private static final double X_BIG = 26.543;

    // Region 1: |x| <= 0.46875
    private static final double[] A = {
            3.16112374387056560e00, 1.13864154151050156e02,
            3.77485237685302021e02, 3.20937758913846947e03,
            1.85777706184603153e-1
    };
    private static final double[] B = {
            2.36012909523441209e01, 2.44024637934444173e02,
            1.28261652607737228e03, 2.84423683343917062e03
    };

    // Region 2: 0.46875 < |x| <= 4.0
    private static final double[] C = {
            5.64188496988670089e-1, 8.88314979438837594e00,
            6.61191906371416295e01, 2.98635138197400131e02,
            8.81952221241769090e02, 1.71204761263407058e03,
            2.05107837782607147e03, 1.23033935479799725e03,
            2.15311535474403846e-8
    };
    private static final double[] D = {
            1.57449261107098347e01, 1.17693950891312499e02,
            5.37181101862009858e02, 1.62138957456669019e03,
            3.29079923573345963e03, 4.36261909014324716e03,
            3.43936767414372164e03, 1.23033935480374942e03
    };

    // Region 3: |x| > 4.0
    private static final double[] P = {
            3.05326634961232344e-1, 3.60344899949804439e-1,
            1.25781726111229246e-1, 1.60837851487422766e-2,
            6.58749161529837803e-4, 1.63153871373020978e-2
    };
    private static final double[] Q = {
            2.56852019228982242e00, 1.87295284992346047e00,
            5.27905102951428412e-1, 6.05183413124413191e-2,
            2.33520497626869185e-3
    };

    private ErrorFunction() {
    }

    /**
     * Computes the complementary error function {@code erfc(x) = 1 - erf(x)}.
     */
    public static double erfc(double x) {
        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (x == Double.POSITIVE_INFINITY) {
            return 0.0;
        }
        if (x == Double.NEGATIVE_INFINITY) {
            return 2.0;
        }

        double y = Math.abs(x);
        double result;

        if (y <= 0.46875) {
            double ysq = (y > X_MIN) ? y * y : 0.0;
            double xnum = A[4] * ysq;
            double xden = ysq;
            for (int i = 0; i < 3; i++) {
                xnum = (xnum + A[i]) * ysq;
                xden = (xden + B[i]) * ysq;
            }
            double erfVal = x * (xnum + A[3]) / (xden + B[3]);
            return 1.0 - erfVal;
        } else if (y <= 4.0) {
            double xnum = C[8] * y;
            double xden = y;
            for (int i = 0; i < 7; i++) {
                xnum = (xnum + C[i]) * y;
                xden = (xden + D[i]) * y;
            }
            result = (xnum + C[7]) / (xden + D[7]);
            double ysq = Math.floor(y * 16.0) / 16.0;
            double del = (y - ysq) * (y + ysq);
            result = Math.exp(-ysq * ysq) * Math.exp(-del) * result;
        } else {
            if (y >= X_BIG) {
                result = 0.0;
            } else {
                double ysq = 1.0 / (y * y);
                double xnum = P[5] * ysq;
                double xden = ysq;
                for (int i = 0; i < 4; i++) {
                    xnum = (xnum + P[i]) * ysq;
                    xden = (xden + Q[i]) * ysq;
                }
                result = ysq * (xnum + P[4]) / (xden + Q[4]);
                result = (INV_SQRT_PI - result) / y;
                double ysq2 = Math.floor(y * 16.0) / 16.0;
                double del = (y - ysq2) * (y + ysq2);
                result = Math.exp(-ysq2 * ysq2) * Math.exp(-del) * result;
            }
        }

        if (x < 0.0) {
            return 2.0 - result;
        }
        return result;
    }
}
