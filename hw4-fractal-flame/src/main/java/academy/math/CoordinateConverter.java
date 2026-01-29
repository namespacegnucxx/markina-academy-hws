package academy.math;

public class CoordinateConverter {
    private static final double WORLD_MIN = -2.0;
    private static final double WORLD_MAX = 2.0;

    public static Point<Integer> getWorldPoint(Point<Double> point, int width, int height) {
        return new Point<>((int) (normalize(clamp(point.x())) * (width - 1)), (int)
                ((1 - normalize(clamp(point.y()))) * (height - 1)));
    }

    public static double clamp(double v) {
        return MathUtils.clamp(WORLD_MIN, WORLD_MAX, v);
    }

    public static double normalize(double v) {
        return MathUtils.normalize(WORLD_MIN, WORLD_MAX, v);
    }
}
