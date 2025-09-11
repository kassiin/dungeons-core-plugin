package brcomkassin.collections.util;

import java.util.LinkedHashMap;
import java.util.Map;

public final class RomanNumberUtil {

    private static final Map<String, Integer> romanValues = new LinkedHashMap<>();

    static {
        romanValues.put("M", 1000);
        romanValues.put("CM", 900);
        romanValues.put("D", 500);
        romanValues.put("CD", 400);
        romanValues.put("C", 100);
        romanValues.put("XC", 90);
        romanValues.put("L", 50);
        romanValues.put("XL", 40);
        romanValues.put("X", 10);
        romanValues.put("IX", 9);
        romanValues.put("V", 5);
        romanValues.put("IV", 4);
        romanValues.put("I", 1);

    }

    private RomanNumberUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static String toRoman(int number) {
        if (number < 1 || number > 3999) {
            throw new IllegalArgumentException("Input must be between 1 and 3999");
        }

        StringBuilder roman = new StringBuilder();

        for (Map.Entry<String, Integer> entry : romanValues.entrySet()) {
            String symbol = entry.getKey();
            int value = entry.getValue();

            while (number >= value) {
                roman.append(symbol);
                number -= value;
            }
        }

        return roman.toString();
    }

    public static int romanToInt(String s) {
        if (s == null || s.isEmpty()) {
            return 0;
        }

        Map<Character, Integer> charMap = Map.of(
                'I', 1, 'V', 5, 'X', 10, 'L', 50, 'C', 100, 'D', 500, 'M', 1000
        );

        int result = 0;
        int prevValue = 0;

        for (int i = s.length() - 1; i >= 0; i--) {
            char currentChar = Character.toUpperCase(s.charAt(i));
            int currentValue = charMap.getOrDefault(currentChar, 0);

            if (currentValue < prevValue) {
                result -= currentValue;
            } else {
                result += currentValue;
            }
            prevValue = currentValue;
        }

        return result;
    }
}
