package academy.nonlinear.functions;

import academy.math.Point;
import academy.nonlinear.NonLinearFunction;

public class PolarFunction implements NonLinearFunction {
    @Override
    public Point<Double> apply(Point<Double> point) {
        double x = point.x();
        double y = point.y();

        if (x == 0) return new Point<>(0.0, 0.0);

        double angle = Math.atan(y / x);
        double r = Math.sqrt(x * x + y * y);
        return new Point<>(angle, r - 1);
    }
}
