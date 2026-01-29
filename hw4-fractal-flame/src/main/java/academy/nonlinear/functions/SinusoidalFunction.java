package academy.nonlinear.functions;

import academy.math.Point;
import academy.nonlinear.NonLinearFunction;

public class SinusoidalFunction implements NonLinearFunction {
    @Override
    public Point<Double> apply(Point<Double> point) {
        return new Point<>(Math.sin(point.x()), Math.sin(point.y()));
    }
}
