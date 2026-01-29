package academy;

import academy.algorithm.GeneratorFactory;
import academy.algorithm.NoPathFoundException;
import academy.algorithm.SolverFactory;
import academy.algorithm.generator.Generator;
import academy.algorithm.solver.Solver;
import academy.maze.Maze;
import academy.maze.Path;
import academy.maze.Point;
import academy.ui.ConsoleOutputPrinter;
import academy.ui.OutputPrinter;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "maze-app",
        mixinStandardHelpOptions = true,
        version = "Maze App 1.0",
        description = "Maze generator and solver CLI application.",
        subcommands = {Application.GenerateCommand.class, Application.SolveCommand.class})
public class Application implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(Application.class);

    private final OutputPrinter printer;

    public Application(OutputPrinter printer) {
        this.printer = printer;
    }

    /** Main entry point */
    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application(new ConsoleOutputPrinter())).execute(args);
        System.exit(exitCode);
    }

    /**
     * Print to console or save to file
     *
     * @param content text to print or save
     * @param outputFile file to save
     * @param entityType for logging (Maze or Solution)
     * @param printer output printer
     */
    private static void saveOrPrint(String content, File outputFile, String entityType, OutputPrinter printer) {
        try {
            if (outputFile != null) {
                Files.writeString(outputFile.toPath(), content);
                LOGGER.info("{} saved to file: {}", entityType, outputFile);
            } else {
                printer.println(content);
                LOGGER.info("{} displayed in console", entityType);
            }
        } catch (IOException e) {
            printer.println(content);
            LOGGER.warn("{} displayed in console due to I/O error: {}", entityType, e.getMessage());
        }
    }

    /** Run when no subcommand is provided */
    @Override
    public void run() {
        printer.println("Use --help to see available commands.");
    }

    /**
     * GenerateCommand - generates a maze with specified algorithm and size. Supported algorithms: dfs, prim,
     * sidewinder, kruskal
     */
    @Command(name = "generate", description = "Generate a maze with specified algorithm and dimensions.")
    static class GenerateCommand implements Runnable {

        private static final Logger LOGGER = LoggerFactory.getLogger(GenerateCommand.class);
        private final GeneratorFactory generatorFactory = new GeneratorFactory();

        @Option(
                names = {"-a", "--algorithm"},
                required = true,
                description = "Algorithm for maze generation: dfs, prim")
        String algorithm;

        @Option(
                names = {"-w", "--width"},
                required = true,
                description = "Width of the maze")
        int width;

        @Option(
                names = {"-h", "--height"},
                required = true,
                description = "Height of the maze")
        int height;

        @Option(
                names = {"-o", "--output"},
                description = "Output file for saving the result")
        File outputFile;

        @CommandLine.ParentCommand
        private Application parent;

        @Override
        public void run() {
            OutputPrinter printer = parent.printer;

            LOGGER.info(
                    "Generating maze: algorithm={}, size={}x{}, output={}",
                    algorithm,
                    width,
                    height,
                    outputFile != null ? outputFile : "console");

            if (width <= 0 || height <= 0 || width * height > 1_000_000) {
                printer.println("Invalid height and width parameters");
                LOGGER.error("Invalid height and width parameters");
                return;
            }

            Generator generator;
            try {
                generator = generatorFactory.getGenerator(algorithm);
            } catch (IllegalArgumentException e) {
                printer.println(e.getMessage());
                LOGGER.error("Invalid generation algorithm", e);
                return;
            }

            Maze maze = generator.generate(width + 2, height + 2);
            String mazeOutput = maze.toString();
            saveOrPrint(mazeOutput, outputFile, "Maze", printer);
        }
    }

    /**
     * SolveCommand - solves a maze with specified algorithm. Supported algorithms: dfs, bfs (which is dijkstra for
     * unweighted graph), astar
     */
    @Command(name = "solve", description = "Solve a maze with specified algorithm and points.")
    static class SolveCommand implements Runnable {

        private static final Logger LOGGER = LoggerFactory.getLogger(SolveCommand.class);
        private final SolverFactory solverFactory = new SolverFactory();

        @Option(
                names = {"-f", "--file"},
                required = true,
                description = "Maze file to solve")
        File inputFile;

        @Option(
                names = {"-s", "--start"},
                required = true,
                description = "Start point in format x,y")
        String start;

        @Option(
                names = {"-e", "--end"},
                required = true,
                description = "End point in format x,y")
        String end;

        @Option(
                names = {"-a", "--algorithm"},
                description = "Algorithm for solving: dfs, astar")
        String algorithm;

        @Option(
                names = {"-o", "--output"},
                description = "Output file for saving the result")
        File outputFile;

        @CommandLine.ParentCommand
        private Application parent;

        @Override
        public void run() {
            OutputPrinter printer = parent.printer;
            logStartInfo();

            Maze maze = loadMazeFromFile(printer);
            if (maze == null) return;

            Point[] points = parseStartAndEndPoints(printer);
            if (points == null) return;

            Point startPoint = points[0];
            Point endPoint = points[1];

            if (!validatePoints(maze, startPoint, endPoint, printer)) return;

            Solver solver = createSolver(printer);
            if (solver == null) return;

            solveAndOutput(maze, startPoint, endPoint, solver, printer);
        }

        private void logStartInfo() {
            LOGGER.info(
                    "Solving maze: algorithm={}, file={}, start={}, end={}, output={}",
                    algorithm,
                    inputFile,
                    start,
                    end,
                    outputFile);
        }

        private Maze loadMazeFromFile(OutputPrinter printer) {
            try {
                return Maze.fromFile(inputFile);
            } catch (IOException | IllegalArgumentException e) {
                printer.println("Unable to create maze from file: " + e.getMessage());
                LOGGER.error("Unable to create maze from file", e);
                return null;
            }
        }

        private Point[] parseStartAndEndPoints(OutputPrinter printer) {
            try {
                Point startPoint = Point.fromString(start);
                Point endPoint = Point.fromString(end);
                return new Point[] {startPoint, endPoint};
            } catch (IllegalArgumentException e) {
                printer.println(e.getMessage());
                return null;
            }
        }

        private boolean validatePoints(Maze maze, Point startPoint, Point endPoint, OutputPrinter printer) {
            return validatePoint(maze, startPoint, "Start", printer) && validatePoint(maze, endPoint, "End", printer);
        }

        private boolean validatePoint(Maze maze, Point point, String label, OutputPrinter printer) {
            if (maze.isValidPosition(point)) {
                return true;
            }
            String message = label + " point " + point + " is not a valid cell";
            printer.println("Invalid point format: " + message);
            LOGGER.error("Invalid point format", new IllegalArgumentException(message));
            return false;
        }

        private Solver createSolver(OutputPrinter printer) {
            try {
                return solverFactory.getSolver(algorithm);
            } catch (IllegalArgumentException e) {
                printer.println(e.getMessage());
                LOGGER.error("Invalid solving algorithm", e);
                return null;
            }
        }

        private void solveAndOutput(Maze maze, Point startPoint, Point endPoint, Solver solver, OutputPrinter printer) {
            try {
                Path path = solver.solve(maze, startPoint, endPoint);
                String solutionOutput = maze.withPath(path);
                saveOrPrint(solutionOutput, outputFile, "Solution", printer);
            } catch (NoPathFoundException e) {
                printer.println("No path found from start: " + start + " to end: " + end);
                LOGGER.error("No path found from start: {} to end: {}", start, end);
            }
        }
    }
}
