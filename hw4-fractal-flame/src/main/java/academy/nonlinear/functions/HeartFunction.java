package academy.nonlinear.functions;

import academy.math.Point;
import academy.nonlinear.NonLinearFunction;

public class HeartFunction implements NonLinearFunction {
    @Override
    public Point<Double> apply(Point<Double> point) {
        double x = point.x();
        double y = point.y();

        double r = Math.sqrt(x * x + y * y);
        double angle = Math.atan2(y, x);

        double newX = r * Math.sin(r * angle);
        double newY = -r * Math.cos(r * angle);

        return new Point<>(newX, newY);
    }
}
