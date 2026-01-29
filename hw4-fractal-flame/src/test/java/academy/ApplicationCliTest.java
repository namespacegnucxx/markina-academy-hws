package academy;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.config.AppConfig;
import java.io.File;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import picocli.CommandLine;

public class ApplicationCliTest {

    static Stream<Arguments> invalidCliArgs() {
        return Stream.of(
                Arguments.of((Object) new String[] {"--width", "-1"}),
                Arguments.of((Object) new String[] {"--height", "0"}),
                Arguments.of((Object) new String[] {"--threads", "0"}),
                Arguments.of((Object) new String[] {"--iteration-count", "-10"}),
                Arguments.of((Object) new String[] {"--functions", "sinusoidal:0"}),
                Arguments.of((Object) new String[] {"--functions", "unknown:1.0"}));
    }

    private int run(String... args) {
        return new CommandLine(new Application()).execute(args);
    }

    @ParameterizedTest
    @MethodSource("invalidCliArgs")
    void invalidCliArgumentsShouldFail(String[] args) {
        int exitCode = run(args);
        assertThat(exitCode).isEqualTo(1);
    }

    @Test
    void testInvalidAffineParamsShouldFail() {
        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        String[] args = {"-f", "sinusoidal:1,heart:1", "-ap", "0,0,0,0,0,0"};

        int exitCode = cmd.execute(args);

        assertThat(exitCode).isEqualTo(1);
    }

    @Test
    void cliOverridesConfig() throws Exception {
        File cfg = TempFileUtils.tempConfig(
                """
            {
              "width": 800,
              "height": 600
            }
            """);

        File out = TempFileUtils.tempOutput();

        Application app = new Application();
        int code = new CommandLine(app)
                .execute(
                        "--config", cfg.getAbsolutePath(),
                        "--width", "1200",
                        "--height", "700",
                        "--iteration-count", "1",
                        "--output-path", out.getAbsolutePath());

        assertEquals(0, code);
        AppConfig config = app.resolveConfig();
        assertEquals(1200, config.width());
        assertEquals(700, config.height());
        assertEquals(1, config.iterationCount());
        assertEquals(out.getAbsolutePath(), config.outputPath());
    }

    @Test
    void configOverridesDefault() throws Exception {
        File cfg = TempFileUtils.tempConfig(
                """
            {
              "width": 640,
              "height": 480,
              "iterationCount": 1
            }
            """);

        File out = TempFileUtils.tempOutput();

        Application app = new Application();
        int code = new CommandLine(app)
                .execute(
                        "--config", cfg.getAbsolutePath(),
                        "--output-path", out.getAbsolutePath());

        assertEquals(0, code);
        AppConfig config = app.resolveConfig();
        assertEquals(640, config.width());
        assertEquals(480, config.height());
        assertEquals(1, config.iterationCount());
        assertEquals(out.getAbsolutePath(), config.outputPath());
    }

    @Test
    void defaultValuesUsedWhenNothingProvided() throws Exception {
        File out = TempFileUtils.tempOutput();

        Application app = new Application();
        int code = new CommandLine(app).execute("--iteration-count", "1", "--output-path", out.getAbsolutePath());

        assertEquals(0, code);
        AppConfig config = app.resolveConfig();
        assertEquals(1920, config.width());
        assertEquals(1080, config.height());
        assertEquals(1, config.iterationCount());
        assertEquals(out.getAbsolutePath(), config.outputPath());
    }

    @Test
    void cliSeedOverridesConfigSeed() throws Exception {
        File cfg = TempFileUtils.tempConfig("""
            {
              "seed": 111
            }
            """);

        File out = TempFileUtils.tempOutput();

        Application app = new Application();
        int code = new CommandLine(app)
                .execute(
                        "--config",
                        cfg.getAbsolutePath(),
                        "--seed",
                        "222",
                        "--iteration-count",
                        "1",
                        "--output-path",
                        out.getAbsolutePath());

        assertEquals(0, code);
        AppConfig config = app.resolveConfig();
        assertEquals(222L, config.seed());
    }

    @Test
    void defaultFunctionIsUsed() throws Exception {
        File out = TempFileUtils.tempOutput();

        Application app = new Application();
        int code = new CommandLine(app).execute("--iteration-count", "1", "--output-path", out.getAbsolutePath());

        assertEquals(0, code);
        AppConfig config = app.resolveConfig();
        assertEquals(1, config.functions().size());
        assertEquals("sinusoidal", config.functions().getFirst().name());
        assertEquals(1.0, config.functions().getFirst().weight());
    }

    @Test
    void cliFunctionsOverrideConfigFunctions() throws Exception {
        File cfg = TempFileUtils.tempConfig(
                """
            {
              "functions": [
                { "name": "sinusoidal", "weight": 1.0 }
              ]
            }
            """);

        File out = TempFileUtils.tempOutput();

        Application app = new Application();
        int code = new CommandLine(app)
                .execute(
                        "--config",
                        cfg.getAbsolutePath(),
                        "--functions",
                        "polar:1.0",
                        "--iteration-count",
                        "1",
                        "--output-path",
                        out.getAbsolutePath());

        assertEquals(0, code);
        AppConfig config = app.resolveConfig();
        assertEquals(1, config.functions().size());
        assertEquals("polar", config.functions().getFirst().name());
        assertEquals(1.0, config.functions().getFirst().weight());
    }
}
