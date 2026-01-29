package academy.nonlinear.functions;

import academy.math.Point;
import academy.nonlinear.NonLinearFunction;

public class DiskFunction implements NonLinearFunction {
    @Override
    public Point<Double> apply(Point<Double> point) {
        double x = point.x();
        double y = point.y();

        double r = Math.sqrt(x * x + y * y);
        double angle = Math.atan2(y, x);

        double newX = 1 / Math.PI * angle * Math.sin(Math.PI * r);
        double newY = 1 / Math.PI * angle * Math.cos(Math.PI * r);

        return new Point<>(newX, newY);
    }
}
