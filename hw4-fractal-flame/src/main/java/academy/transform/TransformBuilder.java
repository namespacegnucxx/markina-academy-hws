package academy.transform;

import academy.config.AppConfig;
import academy.nonlinear.NonLinearFunction;
import academy.nonlinear.NonLinearFunctionFactory;
import java.awt.Color;

public class TransformBuilder {
    public static Transform[] buildTransforms(AppConfig config) {
        int count = config.affineParams().size();
        Transform[] transforms = new Transform[count];

        for (int i = 0; i < count; i++) {
            AppConfig.AffineParam affine = config.affineParams().get(i);
            String functionName = config.functions().get(i).name();
            double weight = config.functions().get(i).weight();

            NonLinearFunction function = NonLinearFunctionFactory.get(functionName);
            Color color = generateColor(i, count);

            transforms[i] = new Transform(affine, function, weight, color);
        }

        return transforms;
    }

    private static Color generateColor(int index, int total) {
        float hue = (float) index / total;
        return Color.getHSBColor(hue, 1.0f, 1.0f);
    }
}
