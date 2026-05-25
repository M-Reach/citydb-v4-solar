package util.log;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

public class MemoryLogUtil {
    public static long usedMemory() {
        long mb = 1024l * 1024;
        return (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / mb;
    }

    public static String usedMemoryString() {
        String unit;
        long usedMem = usedMemory();
        if (usedMem > 10000) {
            unit = " GB";
            usedMem = usedMem / 1000;
        } else {
            unit = " MB";
        }

        DecimalFormat formatter = (DecimalFormat) NumberFormat.getInstance(Locale.GERMANY);
        DecimalFormatSymbols symbols = formatter.getDecimalFormatSymbols();
        symbols.setGroupingSeparator(' ');
        formatter.setDecimalFormatSymbols(symbols);
        return formatter.format(usedMem) + unit;
    }
}
