package academy.transform;

import academy.config.AppConfig;
import academy.math.Point;
import academy.nonlinear.NonLinearFunction;
import java.awt.Color;

public class Transform {
    private final AppConfig.AffineParam affine;
    private final NonLinearFunction function;
    private final double weight;
    private final Color color;

    public Transform(AppConfig.AffineParam affine, NonLinearFunction function, double weight, Color color) {
        this.affine = affine;
        this.function = function;
        this.weight = weight;
        this.color = color;
    }

    public Point<Double> apply(Point<Double> point) {
        double newX = affine.a() * point.x() + affine.b() * point.y() + affine.c();

        double newY = affine.d() * point.x() + affine.e() * point.y() + affine.f();

        return function.apply(new Point<>(newX, newY));
    }

    public double weight() {
        return weight;
    }

    public Color color() {
        return color;
    }
}
