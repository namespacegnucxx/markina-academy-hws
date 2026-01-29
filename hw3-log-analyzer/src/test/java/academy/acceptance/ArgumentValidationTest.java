package academy.acceptance;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import academy.Application;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

public class ArgumentValidationTest {

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "src/test/resources/results.txt"),
                Arguments.of("json", "src/test/resources/results.md"),
                Arguments.of("adoc", "src/test/resources/results.ad"));
    }

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {
        String[] args = {"-p", "src/test/resources/nonexistent.log", "-f", "json", "-o", "out.json"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }

    @Test
    @DisplayName("На вход передан невалидный удаленный файл и обычная HTML-страница")
    void testRemoteFiles() {
        String[] args = {
            "-p", "https://en.wikipedia.org/wiki/Main_Page",
            "-f", "json",
            "-o", "src/test/resources/wiki.json"
        };

        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {".adoc", ".json", ".md"})
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) {
        String[] args = {"-p", "src/test/resources/file" + extension, "-f", "json", "-o", "out.json"};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }

    @Test
    @DisplayName("Параметр --from позже, чем --to (включены часы и минуты)")
    void invalidFromAfterToWithTime() {
        String[] args = {
            "-p", "src/test/resources/log-examples.txt",
            "-f", "json",
            "-o", "out.json",
            "--from", "01.01.2025 10:30",
            "--to", "01.01.2025 09:30"
        };
        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }

    @Test
    @DisplayName("Параметр --from позже, чем --to (даты без времени)")
    void invalidFromAfterToDatesOnly() {
        String[] args = {
            "-p", "src/test/resources/log-examples.txt",
            "-f", "json",
            "-o", "out.json",
            "--from", "01.01.2025",
            "--to", "31.12.2024"
        };
        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "2025.01.01 25:00",
                "31.02.2025",
                "2025-13-01",
                "today",
                "01.01.2025 12:60",
            })
    @DisplayName("На вход переданы невалидные параметры --from / --to")
    void invalidFromToParameters(String invalidValue) {
        String[] argsFrom = {
            "-p", "src/test/resources/log-examples.txt",
            "-f", "json",
            "-o", "out.json",
            "--from", invalidValue
        };

        String[] argsTo = {
            "-p", "src/test/resources/log-examples.txt",
            "-f", "json",
            "-o", "out.json",
            "--to", invalidValue
        };

        int exitCodeFrom = new CommandLine(new Application()).execute(argsFrom);
        int exitCodeTo = new CommandLine(new Application()).execute(argsTo);

        assertThat(exitCodeFrom).as("Invalid --from: " + invalidValue).isEqualTo(2);
        assertThat(exitCodeTo).as("Invalid --to: " + invalidValue).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {".txt", ".docx", ".log"})
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) {
        String[] args = {"-p", "src/test/resources/log-examples.txt", "-f", format, "-o", "out" + format};
        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некорректным расширением")
    void test6(String format, String outputPath) {
        Path input = Path.of("src/test/resources/log-examples.txt");

        String[] args = {
            "-p", input.toString(),
            "-f", format,
            "-o", outputPath
        };

        int exitCode = new CommandLine(new Application()).execute(args);

        assertThat(exitCode).isEqualTo(2);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() throws Exception {
        Path input = Path.of("src/test/resources/log-examples.txt");
        Path output = Path.of("src/test/resources/existing-output.json");

        Files.createDirectories(output.getParent());
        Files.writeString(output, "dummy content");

        String[] args = {
            "-p", input.toString(),
            "-f", "json",
            "-o", output.toString()
        };

        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String argument) {
        String[] args = {
            "-p", "src/test/resources/log-examples.txt",
            "-f", "json",
            "-o", "out.json"
        };

        args = java.util.Arrays.stream(args).filter(s -> !s.equals(argument)).toArray(String[]::new);

        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) {
        String[] args = {"-p", "src/test/resources/log-examples.txt", "-f", "json", "-o", "out.json", argument, "dummy"
        };

        int exitCode = new CommandLine(new Application()).execute(args);
        assertThat(exitCode).isEqualTo(2);
    }
}
