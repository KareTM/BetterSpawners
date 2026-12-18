package kare.betterspawners;

public class MathHelper {
    static String romanize(int number) {
        var symbols = new String[] { "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I" };
        var numbers = new int[] { 1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1 };
        for (var i = 0; i < numbers.length; i++) {
            if (number >= numbers[i]) {
                return symbols[i] + romanize(number - numbers[i]);
            }
        }
        return "";
    }

    static float lerp(float t, float start, float end) {
        if (end < start) {
            t = 1 - t;
            return end + t * (start - end);
        }
        return start + t * (end - start);
    }

    static int lerp(float t, int start, int end) {
        return (int) lerp(t, (float) start, (float)end);
    }
}
