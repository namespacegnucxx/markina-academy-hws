package academy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.algorithm.GeneratorFactory;
import academy.algorithm.SolverFactory;
import academy.algorithm.generator.Generator;
import academy.algorithm.solver.AStarSolver;
import academy.algorithm.solver.BFSSolver;
import academy.algorithm.solver.Solver;
import academy.maze.CellType;
import academy.maze.Maze;
import academy.maze.Path;
import academy.maze.Point;
import academy.ui.MockOutputPrinter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

class PerformanceTest {

    private static final Random RANDOM = new Random();
    private static final int MAZE_WIDTH = 29;
    private static final int MAZE_HEIGHT = 29;
    private static final GeneratorFactory generatorFactory = new GeneratorFactory();
    private static final SolverFactory solverFactory = new SolverFactory();

    private List<Point> getPassages(Maze maze) {
        List<Point> passages = new ArrayList<>();
        for (int row = 0; row < maze.getHeight(); row++) {
            for (int col = 0; col < maze.getWidth(); col++) {
                if (maze.getCell(row, col) == CellType.PATH) {
                    passages.add(new Point(row, col));
                }
            }
        }
        return passages;
    }

    private Point[] pickRandomStartAndEnd(List<Point> passages) {
        Point start = passages.get(RANDOM.nextInt(passages.size()));
        Point end = passages.get(RANDOM.nextInt(passages.size()));
        while (end.equals(start)) {
            end = passages.get(RANDOM.nextInt(passages.size()));
        }
        return new Point[] {start, end};
    }

    private void validatePath(Maze maze, Path path, Point start, Point end) {
        assertNotNull(path, "Path should not be null");
        assertFalse(path.points().isEmpty(), "Path should contain points");
        assertEquals(start, path.points().getFirst(), "Path should start at the start point");
        assertEquals(end, path.points().getLast(), "Path should end at the end point");

        for (Point point : path.points()) {
            assertNotEquals(CellType.WALL, maze.getCell(point.row(), point.col()), "Path must not go through walls");
        }

        for (int i = 1; i < path.points().size(); i++) {
            Point previous = path.points().get(i - 1);
            Point current = path.points().get(i);
            int dr = Math.abs(previous.row() - current.row());
            int dc = Math.abs(previous.col() - current.col());
            assertTrue((dr == 1 && dc == 0) || (dr == 0 && dc == 1), "Path must move only to adjacent cells");
        }
    }

    @RepeatedTest(100)
    void shouldSolveRandomMazeWithRandomStartEndAndSolver() {
        // Arrange
        Generator generator = generatorFactory.getRandomGenerator();
        Solver solver = solverFactory.getRandomSolver();

        Maze maze = generator.generate(MAZE_WIDTH, MAZE_HEIGHT);
        List<Point> passages = getPassages(maze);
        Point[] points = pickRandomStartAndEnd(passages);
        Point start = points[0];
        Point end = points[1];

        // Act
        Path path = solver.solve(maze, start, end);

        // Assert
        validatePath(maze, path, start, end);
    }

    @RepeatedTest(20)
    void bfsAndAStarShouldFindPathsOfEqualLength() {
        // Arrange
        Generator generator = generatorFactory.getRandomGenerator();
        Maze maze = generator.generate(MAZE_WIDTH, MAZE_HEIGHT);
        List<Point> passages = getPassages(maze);
        Point[] points = pickRandomStartAndEnd(passages);
        Point start = points[0];
        Point end = points[1];

        BFSSolver bfs = new BFSSolver();
        AStarSolver astar = new AStarSolver();

        // Act
        Path bfsPath = bfs.solve(maze, start, end);
        Path astarPath = astar.solve(maze, start, end);

        // Assert
        assertNotNull(bfsPath, "BFS should return a non-null path");
        assertNotNull(astarPath, "A* should return a non-null path");
        assertEquals(
                bfsPath.points().size(),
                astarPath.points().size(),
                "BFS and A* must find paths of equal length on uniform-cost mazes");
    }

    @ParameterizedTest
    @ValueSource(strings = {"dijkstra", "astar"})
    void shouldReportNoPathFound(String algorithm) {
        // Arrange
        MockOutputPrinter printer = new MockOutputPrinter();
        CommandLine cmd = new CommandLine(new Application(printer));

        // Act
        cmd.execute(
                "solve",
                "-f",
                "src/test/resources/test_cases/maze-no-solution.txt",
                "-s",
                "1,1",
                "-e",
                "3,7",
                "-a",
                algorithm);

        // Assert
        assertThat(printer.getLines()).contains("No path found");
    }
}
