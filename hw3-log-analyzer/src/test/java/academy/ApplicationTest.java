package academy;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

public class ApplicationTest {
    @Test
    @DisplayName("Базовая проверка с несколькими входными файлами")
    void happyPathMultipleFilesTest() throws Exception {
        Path input1 = Path.of("src/test/resources/log-examples.txt");
        Path input2 = Path.of("src/test/resources/log-damaged.txt");
        Path output = Path.of("src/test/resources/happy-output.json");

        Files.deleteIfExists(output);

        String[] args = {
            "-p", input1.toString(),
            "-p", input2.toString(),
            "-f", "json",
            "-o", output.toString()
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertThat(exitCode).isZero();
        assertThat(Files.exists(output)).isTrue();
    }

    @Test
    @DisplayName("Проверка работы с лог-файлом по URL")
    void happyPathWithUrlTest() throws Exception {
        String url =
                "https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs";
        Path output = Path.of("src/test/resources/happy-output-url.json");

        Files.deleteIfExists(output);

        String[] args = {"-p", url, "-f", "json", "-o", output.toString()};

        int exitCode = new CommandLine(new Application()).execute(args);

        assertThat(exitCode).isZero();
        assertThat(Files.exists(output)).isTrue();
    }
}
