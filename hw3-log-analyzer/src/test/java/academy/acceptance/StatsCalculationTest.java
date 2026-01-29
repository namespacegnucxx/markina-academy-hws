package academy.acceptance;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.Application;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

public class StatsCalculationTest {

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() throws Exception {
        Path input = Path.of("src/test/resources/log-mini.txt");
        Path output = Path.of("src/test/resources/expected-output.json");
        Path expected = Path.of("src/test/resources/expected-output.json");

        Files.deleteIfExists(output);

        String[] args = {
            "-p", input.toString(),
            "-f", "json",
            "-o", output.toString()
        };

        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isZero();
        assertThat(Files.exists(output)).isTrue();

        byte[] actualBytes = Files.readAllBytes(output);
        byte[] expectedBytes = Files.readAllBytes(expected);
        assertThat(actualBytes).isEqualTo(expectedBytes);
    }
}
