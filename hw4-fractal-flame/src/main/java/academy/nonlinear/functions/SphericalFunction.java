package academy.nonlinear.functions;

import academy.math.Point;
import academy.nonlinear.NonLinearFunction;

public class SphericalFunction implements NonLinearFunction {
    @Override
    public Point<Double> apply(Point<Double> point) {
        double x = point.x();
        double y = point.y();
        double r2 = x * x + y * y;
        if (r2 == 0) return new Point<>(0.0, 0.0);
        return new Point<>(x / r2, y / r2);
    }
}
