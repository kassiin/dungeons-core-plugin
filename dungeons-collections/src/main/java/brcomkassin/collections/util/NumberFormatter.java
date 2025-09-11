package brcomkassin.collections.util;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;

public class NumberFormatter {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");
    private static final List<String> SUFFIXES = Arrays.asList("", "K", "M", "B");

    public static String format(double value) {
        if (value < 1000.0)
            return String.valueOf(value);
        int index = 0;
        while ((value / 1000.0) >= 1.0) {
            value /= 1000.0;
            index++;
        }
        return DECIMAL_FORMAT.format(value) + SUFFIXES.get(index);
    }
}
