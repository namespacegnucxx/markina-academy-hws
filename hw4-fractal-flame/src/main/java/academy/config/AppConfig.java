package academy.config;

import java.util.List;

public record AppConfig(
        Integer width,
        Integer height,
        Long seed,
        Integer iterationCount,
        String outputPath,
        Integer threads,
        List<AffineParam> affineParams,
        List<FunctionConfig> functions) {
    public record AffineParam(double a, double b, double c, double d, double e, double f) {}

    public record FunctionConfig(String name, double weight) {}
}
