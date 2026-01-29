package academy;

import static org.assertj.core.api.Assertions.assertThat;

import academy.ui.MockOutputPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

class BlackBoxTest {

    private MockOutputPrinter printer;

    @BeforeEach
    void setUp() {
        printer = new MockOutputPrinter();
    }

    @Test
    void shouldShowErrorForInvalidSize() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute("generate", "-a", "dfs", "-w", "0", "-h", "0");

        // Assert
        assertThat(printer.getLines()).contains("Invalid height and width parameters");
    }

    @Test
    void shouldShowErrorForTooLargeMaze() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute("generate", "-a", "dfs", "-w", "2000", "-h", "2000");

        // Assert
        assertThat(printer.getLines()).contains("Invalid height and width parameters");
    }

    @Test
    void shouldShowErrorForUnknownGenerator() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute("generate", "-a", "unknown", "-w", "5", "-h", "5");

        // Assert
        assertThat(printer.getLines()).contains("Unknown generator");
    }

    @Test
    void shouldShowErrorForMissingMazeFile() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute("solve", "-f", "nonexistent.txt", "-s", "1,1", "-e", "2,2", "-a", "dijkstra");

        // Assert
        assertThat(printer.getLines()).contains("Unable to create maze from file");
    }

    @Test
    void shouldShowErrorForInvalidStartPointFormat() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute(
                "solve",
                "-f",
                "src/test/resources/test_cases/maze-to-solve.txt",
                "-s",
                "abc",
                "-e",
                "2,2",
                "-a",
                "dijkstra");

        // Assert
        assertThat(printer.getLines()).contains("Invalid point format");
    }

    @Test
    void shouldShowErrorForUnknownSolverAlgorithm() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute(
                "solve",
                "-f",
                "src/test/resources/test_cases/maze-to-solve.txt",
                "-s",
                "1,1",
                "-e",
                "1,1",
                "-a",
                "unknown");

        // Assert
        assertThat(printer.getLines()).contains("Unknown solver");
    }

    @Test
    void shouldShowHelpHintWhenNoArgs() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute();

        // Assert
        assertThat(printer.getLines()).contains("Use --help to see available commands.");
    }

    @Test
    void shouldShowErrorWhenStartOrEndOutOfBounds() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute(
                "solve",
                "-f",
                "src/test/resources/test_cases/maze-to-solve.txt",
                "-s",
                "100,100",
                "-e",
                "100,1",
                "-a",
                "dijkstra");

        // Assert
        assertThat(printer.getLines()).contains("is not a valid cell");
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "src/test/resources/test_cases/invalid-maze1.txt",
                "src/test/resources/test_cases/invalid-maze2.txt",
                "src/test/resources/test_cases/invalid-maze3.txt"
            })
    void shouldShowErrorForInvalidMazeFiles(String mazeFilePath) {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute("solve", "-f", mazeFilePath, "-s", "1,1", "-e", "2,2", "-a", "dijkstra");

        // Assert
        assertThat(printer.getLines()).contains("Unable to create maze from file");
    }

    @Test
    void shouldGenerateMazeAndSaveToFile() {
        // Arrange
        CommandLine cmd = new CommandLine(new Application(printer));
        String generatedFile = "src/test/resources/test_cases/generated.txt";

        // Act
        cmd.execute("generate", "-a", "sidewinder", "-w", "29", "-h", "29", "-o", generatedFile);

        // Assert
        assertThat(java.nio.file.Files.exists(java.nio.file.Path.of(generatedFile)))
                .as("Generated maze file should exist")
                .isTrue();
    }
}
