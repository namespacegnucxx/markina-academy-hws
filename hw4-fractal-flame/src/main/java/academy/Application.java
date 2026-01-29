package academy;

import academy.config.AppConfig;
import academy.generation.FractalGenerator;
import academy.nonlinear.NonLinearFunctionFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(name = "fractal", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    @Option(names = {"-w", "--width"})
    private Integer width;

    @Option(names = {"-h", "--height"})
    private Integer height;

    @Option(names = {"--seed"})
    private Long seed;

    @Option(names = {"-i", "--iteration-count"})
    private Integer iterationCount;

    @Option(names = {"-o", "--output-path"})
    private String outputPath;

    @Option(names = {"-t", "--threads"})
    private Integer threads;

    @Option(names = {"-ap", "--affine-params"})
    private String affineParamsStr;

    @Option(names = {"-f", "--functions"})
    private String functionsStr;

    @Option(names = {"--config"})
    private File configPath;

    public static void main(String[] args) {
        System.exit(new CommandLine(new Application()).execute(args));
    }

    @Override
    public void run() {
        try {
            LOGGER.info("Starting fractal flame generator");

            AppConfig config = resolveConfig();

            logConfig(config);
            generateFractal(config);

            LOGGER.info("Done");

        } catch (IOException | IllegalArgumentException e) {
            LOGGER.error("Fatal error", e);
            throw new CommandLine.ExecutionException(new CommandLine(this), e.getMessage(), e);
        }
    }

    private void logConfig(AppConfig config) {
        LOGGER.info("Configuration:");
        LOGGER.info("  Size: {}x{}", config.width(), config.height());
        LOGGER.info("  Iterations: {}", config.iterationCount());
        LOGGER.info("  Threads: {}", config.threads());
        LOGGER.info("  Seed: {}", config.seed());
        LOGGER.info("  Output: {}", config.outputPath());
        LOGGER.info("  Affine transforms: {}", config.affineParams().size());
        LOGGER.info("  Functions: {}", config.functions().size());
    }

    AppConfig resolveConfig() throws IOException, IllegalArgumentException {
        AppConfig fileConfig = loadConfigFile();

        int finalWidth = resolve(width, fileValue(fileConfig, AppConfig::width), 1920, v -> v > 0 && v <= 10_000);

        int finalHeight = resolve(height, fileValue(fileConfig, AppConfig::height), 1080, v -> v > 0 && v <= 10_000);

        long finalSeed = resolve(seed, fileValue(fileConfig, AppConfig::seed), 5L, v -> v != 0L);

        int finalIterations =
                resolve(iterationCount, fileValue(fileConfig, AppConfig::iterationCount), 10_000, v -> v >= 0);

        int finalThreads = resolve(threads, fileValue(fileConfig, AppConfig::threads), 1, v -> v > 0);

        String finalOutput = resolve(
                outputPath, fileValue(fileConfig, AppConfig::outputPath), "result.png", s -> s != null && !s.isBlank());

        List<AppConfig.FunctionConfig> functions = resolve(
                parseFunctions(functionsStr),
                fileValue(fileConfig, AppConfig::functions),
                List.of(new AppConfig.FunctionConfig("sinusoidal", 1.0)),
                list -> list != null && !list.isEmpty());

        List<AppConfig.AffineParam> affine = resolve(
                parseAffineParams(affineParamsStr),
                fileValue(fileConfig, AppConfig::affineParams),
                null,
                list -> list != null && !list.isEmpty());

        if (affine == null) {
            LOGGER.info("Generating default affine params ({})", functions.size());
            affine = generateDefaultAffineParams(functions.size());
        } else if (affine.size() != functions.size()) {
            throw new IllegalArgumentException("Affine params count (" + affine.size()
                    + ") must match functions count (" + functions.size() + ")");
        }

        return new AppConfig(
                finalWidth,
                finalHeight,
                finalSeed,
                finalIterations,
                ensurePng(finalOutput),
                finalThreads,
                affine,
                functions);
    }

    private AppConfig loadConfigFile() throws IOException {
        if (configPath != null && configPath.exists()) {
            LOGGER.info("Loading config from {}", configPath.getAbsolutePath());
            return JSON_MAPPER.readValue(configPath, AppConfig.class);
        }
        return null;
    }

    private <T> T resolve(T cli, T cfg, T def, Predicate<T> valid) throws IllegalArgumentException {
        if (cli != null) {
            if (!valid.test(cli)) {
                throw new IllegalArgumentException("Invalid CLI value: " + cli);
            }
            return cli;
        }

        if (cfg != null) {
            if (!valid.test(cfg)) {
                throw new IllegalArgumentException("Invalid config value: " + cfg);
            }
            return cfg;
        }

        return def;
    }

    private <T> T fileValue(AppConfig file, java.util.function.Function<AppConfig, T> getter) {
        return file == null ? null : getter.apply(file);
    }

    private List<AppConfig.AffineParam> parseAffineParams(String input) {
        if (input == null || input.isBlank()) return null;

        try {
            List<AppConfig.AffineParam> list = new ArrayList<>();

            for (String t : input.split("/")) {
                String[] v = t.split(",");
                if (v.length != 6) continue;

                list.add(new AppConfig.AffineParam(
                        Double.parseDouble(v[0].trim()),
                        Double.parseDouble(v[1].trim()),
                        Double.parseDouble(v[2].trim()),
                        Double.parseDouble(v[3].trim()),
                        Double.parseDouble(v[4].trim()),
                        Double.parseDouble(v[5].trim())));
            }
            return list.isEmpty() ? null : list;
        } catch (RuntimeException e) {
            throw new IllegalStateException("Couldn't parse affine params");
        }
    }

    private List<AppConfig.FunctionConfig> parseFunctions(String input) throws IllegalArgumentException {
        if (input == null || input.isBlank()) return null;

        try {
            List<AppConfig.FunctionConfig> list = new ArrayList<>();

            for (String item : input.split(",")) {
                String[] part = item.split(":");
                if (part.length != 2) {
                    throw new IllegalArgumentException(item);
                }

                String name = part[0].trim();
                double weight = Double.parseDouble(part[1].trim());

                if (weight <= 0) {
                    throw new IllegalArgumentException(item);
                }

                NonLinearFunctionFactory.get(name);
                list.add(new AppConfig.FunctionConfig(name, weight));
            }

            return list.isEmpty() ? null : list;
        } catch (RuntimeException e) {
            throw new IllegalStateException("Couldn't parse functions");
        }
    }

    private List<AppConfig.AffineParam> generateDefaultAffineParams(int n) {
        List<AppConfig.AffineParam> list = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            double scale = 0.5;
            double x = i % 2 * 0.3 - 0.15;
            double y = i / 2.0 * 0.3 - 0.15;

            list.add(new AppConfig.AffineParam(scale, 0, x, 0, scale, y));
        }
        return list;
    }

    private String ensurePng(String path) {
        return path.toLowerCase().endsWith(".png") ? path : path + ".png";
    }

    private void generateFractal(AppConfig config) {
        LOGGER.info("Generating fractal...");

        try {
            FractalGenerator generator = new FractalGenerator(config);
            BufferedImage image = generator.generate();
            ImageIO.write(image, "png", Path.of(config.outputPath()).toFile());
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image", e);
        }
    }
}
