package academy.algorithm.generator;

import academy.algorithm.DirectionsUtil;
import academy.maze.CellType;
import academy.maze.Maze;
import academy.maze.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/** Maze generator using Depth-First Search (DFS) algorithm. */
public class DFSGenerator implements Generator {
    public static final List<List<Integer>> DFS_DIRECTIONS =
            List.of(List.of(2, 0), List.of(-2, 0), List.of(0, 2), List.of(0, -2));
    private final Random random;

    public DFSGenerator(Random random) {
        this.random = random;
    }

    public DFSGenerator() {
        this(new Random());
    }

    @Override
    public Maze generate(int height, int width) {
        Maze maze = new Maze(height, width);

        Deque<Point> stack = new ArrayDeque<>();

        int startX = 1;
        int startY = 1;
        maze.cells()[startY][startX] = CellType.PATH;
        stack.push(new Point(startX, startY));

        while (!stack.isEmpty()) {
            Point current = stack.pop();

            List<Point> unvisitedNeighbors = new ArrayList<>();
            DirectionsUtil.addNeighborsMatching(
                    current, maze, DFS_DIRECTIONS, unvisitedNeighbors, cell -> cell == CellType.WALL);

            if (!unvisitedNeighbors.isEmpty()) {
                stack.push(current);
                Point chosen = unvisitedNeighbors.get(random.nextInt(unvisitedNeighbors.size()));

                maze.cells()[DirectionsUtil.selectMiddle(chosen.row(), current.row())][
                                DirectionsUtil.selectMiddle(chosen.col(), current.col())] =
                        CellType.PATH;

                maze.cells()[chosen.row()][chosen.col()] = CellType.PATH;
                stack.push(chosen);
            }
        }

        return maze;
    }
}
