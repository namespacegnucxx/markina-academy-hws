package academy;

import academy.dictionary.DictionaryException;
import academy.engine.Engine;
import academy.engine.InteractiveEngine;
import academy.engine.TestEngine;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import static java.util.Objects.nonNull;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);
    private static final ObjectReader YAML_READER =
        new ObjectMapper(new YAMLFactory()).findAndRegisterModules().reader();
    private static final Predicate<String[]> IS_TESTING_MODE = words ->
        nonNull(words) &&
            words.length == 2 &&
            nonNull(words[0]) && !words[0].isBlank() &&
            nonNull(words[1]);

    @Option(
        names = {"-s", "--font-size"},
        description = "Font size")
    int fontSize;

    @Parameters(
        paramLabel = "<word>",
        description = "Words pair for testing mode")
    private String[] words;

    @Option(
        names = {"-c", "--config"},
        description = "Path to YAML config file")
    private File configPath;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        AppConfig config;
        try {
            config = loadConfig();
        } catch (UncheckedIOException e) {
            LOGGER.atError().setCause(e).log("Failed to load application config");
            return;
        }
        LOGGER.atInfo().addKeyValue("config", config).log("Config content");
        Engine engine;
        if (IS_TESTING_MODE.test(config.words())) {
            LOGGER.atInfo().log("Non-interactive testing mode enabled");
            engine = new TestEngine(config.words()[0], config.words()[1]);
        } else if (config.words() == null || config.words().length == 0) {
            LOGGER.atInfo().log("Interactive mode enabled");
            engine = new InteractiveEngine();
        } else {
            System.out.println("Two arguments required for testing mode, zero arguments required for interactive mode");
            return;
        }
        try {
            String result = engine.play();
            System.out.println(result);
            LOGGER.atInfo().log("Game successfully finished");
        } catch (DictionaryException e) {
            System.out.println("Dictionary exception: " + e);
            LOGGER.atError().setCause(e).log("Dictionary exception");
        }
    }

    private AppConfig loadConfig() {
        if (configPath == null) return new AppConfig(fontSize, words);
        try {
            return YAML_READER.readValue(configPath, AppConfig.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
