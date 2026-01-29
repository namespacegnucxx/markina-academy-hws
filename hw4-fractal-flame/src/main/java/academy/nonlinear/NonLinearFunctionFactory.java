package academy.nonlinear;

import academy.nonlinear.functions.DiskFunction;
import academy.nonlinear.functions.HeartFunction;
import academy.nonlinear.functions.PolarFunction;
import academy.nonlinear.functions.SinusoidalFunction;
import academy.nonlinear.functions.SphericalFunction;
import java.util.Map;

public class NonLinearFunctionFactory {
    private static final Map<String, NonLinearFunction> FUNCTIONS = Map.of(
            "sinusoidal", new SinusoidalFunction(),
            "spherical", new SphericalFunction(),
            "polar", new PolarFunction(),
            "heart", new HeartFunction(),
            "disk", new DiskFunction());

    public static NonLinearFunction get(String name) throws IllegalArgumentException {
        NonLinearFunction function = FUNCTIONS.get(name.toLowerCase());
        if (function == null) {
            throw new IllegalArgumentException("Unsupported function: " + name);
        }
        return function;
    }
}
