package academy.acceptance;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.Application;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import picocli.CommandLine;

public class StatsReportTest {

    @ParameterizedTest(name = "Format={0}, input={1}")
    @DisplayName("Проверка разных комбинаций форматов и входных файлов")
    @CsvSource({
        "json, log-examples.txt",
        "json, log-damaged.txt",
        "adoc, log-examples.txt",
        "adoc, log-damaged.txt",
        "markdown, log-examples.txt",
        "markdown, log-damaged.txt"
    })
    void testAllFormatsAndInputs(String format, String inputFile) throws Exception {
        Path input = Path.of("src/test/resources/" + inputFile);
        assertThat(Files.exists(input)).as("Test input file must exist").isTrue();

        String ext =
                switch (format) {
                    case "markdown" -> "md";
                    case "json" -> "json";
                    case "adoc" -> "adoc";
                    default -> throw new IllegalStateException("Unexpected value: " + format);
                };

        String outputFile = "test-output-" + format + "." + ext;
        Path output = Path.of("src/test/resources/" + outputFile);

        Files.createDirectories(output.getParent());
        Files.deleteIfExists(output);

        String[] args = {
            "-p", input.toString(),
            "-f", format,
            "-o", output.toString()
        };

        CommandLine cmd = new CommandLine(new Application());
        cmd.execute(args);

        assertThat(Files.size(output)).as("Output file must not be empty").isGreaterThan(0L);
    }
}
