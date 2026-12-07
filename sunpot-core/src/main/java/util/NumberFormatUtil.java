package util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

public class NumberFormatUtil {

    public static DecimalFormat US() {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        return (DecimalFormat) nf;
    }

    public static NumberFormat numberFormatUS(int fractionDigits) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setGroupingUsed(false);
        nf.setRoundingMode(RoundingMode.HALF_DOWN);
        nf.setMinimumFractionDigits(fractionDigits);
        nf.setMaximumFractionDigits(fractionDigits);
        return nf;
    }

    public static DecimalFormat getDoubleFormat2() {
        DecimalFormatSymbols otherSymbols = new DecimalFormatSymbols(
          Locale.GERMAN);
        otherSymbols.setDecimalSeparator('.');
        otherSymbols.setGroupingSeparator(',');
        return new DecimalFormat("#,###.00", otherSymbols);
    }

    public static double round1digit(double dbl) {
        if (!Double.isFinite(dbl)) return dbl;
        return new BigDecimal(String.valueOf(dbl))
          .setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    public static double roundndigit(double dbl, int ndigits) {
        if (!Double.isFinite(dbl)) return dbl;
        return new BigDecimal(String.valueOf(dbl))
          .setScale(ndigits, RoundingMode.HALF_UP).doubleValue();
    }

    public static BigDecimal dbltobigdecimal(double dbl, int scale) {
        // return new BigDecimal(dbl).setScale(scale, BigDecimal.ROUND_HALF_UP);
        return new BigDecimal(dbl).setScale(scale, RoundingMode.HALF_UP);
    }

    public static String dbltoString(double dbl, int scale) {

        if (dbl == Double.NEGATIVE_INFINITY) return "-Inf";
        if (dbl == Double.POSITIVE_INFINITY) return "+Inf";

        return new BigDecimal(dbl).setScale(scale, RoundingMode.HALF_UP)
          .toPlainString();
    }
}
