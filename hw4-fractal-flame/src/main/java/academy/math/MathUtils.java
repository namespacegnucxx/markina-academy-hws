package academy.math;

public class MathUtils {
    public static <T extends Number> double clamp(T minValue, T maxValue, T value) {
        double v = value.doubleValue();
        double min = minValue.doubleValue();
        double max = maxValue.doubleValue();
        return Math.max(min, Math.min(max, v));
    }

    public static <T extends Number> double normalize(T minValue, T maxValue, T value) {
        double v = value.doubleValue();
        double min = minValue.doubleValue();
        double max = maxValue.doubleValue();
        return (v - min) / (max - min);
    }
}
