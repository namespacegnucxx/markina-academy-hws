package academy.acceptance;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.Application;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

public class LogFileParsingTest {

    @Test
    @DisplayName("На вход передан валидный локальный log-файл")
    void localFileProcessingTest() throws Exception {
        Path input = Path.of("src/test/resources/log-examples.txt");
        Path output = Path.of("src/test/resources/parsing-local.json");

        Files.deleteIfExists(output);

        String[] args = {
            "-p", input.toString(),
            "-f", "json",
            "-o", output.toString()
        };

        int code = new CommandLine(new Application()).execute(args);

        assertThat(code).isZero();
        assertThat(Files.exists(output)).isTrue();

        String json = Files.readString(output);

        assertThat(json).contains("\"files\"");
        assertThat(json).contains("\"totalRequestsCount\"");
        assertThat(json).contains("\"responseSizeInBytes\"");
        assertThat(json).contains("\"resources\"");
        assertThat(json).contains("\"responseCodes\"");
        assertThat(json).contains("\"requestsPerDate\"");
        assertThat(json).contains("\"uniqueProtocols\"");
    }

    @Test
    @DisplayName("На вход передан валидный удаленный log-файл")
    void remoteFileProcessingTest() throws Exception {
        String url =
                "https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs";
        Path output = Path.of("src/test/resources/parsing-remote.json");

        Files.deleteIfExists(output);

        String[] args = {"-p", url, "-f", "json", "-o", output.toString()};

        int code = new CommandLine(new Application()).execute(args);

        assertThat(code).isZero();
        assertThat(Files.exists(output)).isTrue();

        String json = Files.readString(output);

        assertThat(json).contains("\"files\"");
        assertThat(json).contains("\"totalRequestsCount\"");
        assertThat(json).contains("\"responseSizeInBytes\"");
        assertThat(json).contains("\"resources\"");
        assertThat(json).contains("\"responseCodes\"");
        assertThat(json).contains("\"requestsPerDate\"");
        assertThat(json).contains("\"uniqueProtocols\"");
    }

    @Test
    @DisplayName("На вход передан валидный локальный log-файл, "
            + "часть строк в котором нужно отфильтровать по --from и --to")
    void localFileProcessingAndFilteringTest() throws Exception {
        Path input = Path.of("src/test/resources/log-examples.txt");
        Path output = Path.of("src/test/resources/parsing-filtered.json");

        Files.deleteIfExists(output);

        String[] args = {
            "-p", input.toString(),
            "--from", "2015-05-17",
            "--to", "2015-05-17",
            "-f", "json",
            "-o", output.toString()
        };

        int code = new CommandLine(new Application()).execute(args);

        assertThat(code).isZero();
        assertThat(Files.exists(output)).isTrue();

        String json = Files.readString(output);

        assertThat(json).doesNotContain("\"totalRequestsCount\": 45");
    }

    @Test
    @DisplayName("На вход передан локальный log-файл, часть строк в котором не подходит под формат")
    void damagedLocalFileProcessingTest() throws Exception {
        Path input = Path.of("src/test/resources/log-damaged.txt");
        Path output = Path.of("src/test/resources/parsing-damaged.json");

        Files.deleteIfExists(output);

        String[] args = {
            "-p", input.toString(),
            "-f", "json",
            "-o", output.toString()
        };

        int code = new CommandLine(new Application()).execute(args);

        assertThat(code).isZero();
        assertThat(Files.exists(output)).isTrue();

        String json = Files.readString(output);

        assertThat(json).doesNotContain("\"totalRequestsCount\": 13");
    }
}
