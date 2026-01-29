package academy.algorithm;

import academy.maze.CellType;
import academy.maze.Maze;
import academy.maze.Point;
import java.util.List;
import java.util.function.Predicate;

/** Utility class for handling directional movement and neighbors in a maze. */
public class DirectionsUtil {

    /** The four cardinal directions represented as row and column deltas. */
    public static final List<List<Integer>> DIRECTIONS =
            List.of(List.of(1, 0), List.of(-1, 0), List.of(0, 1), List.of(0, -1));

    /**
     * Adds neighboring points of the current point that satisfy a given condition.
     *
     * @param current the current points
     * @param maze maze
     * @param directions a list of directions to check (row, col deltas)
     * @param result the list where valid neighbors will be added
     * @param condition a predicate that the neighboring cell must satisfy to be added
     */
    public static void addNeighborsMatching(
            Point current,
            Maze maze,
            List<List<Integer>> directions,
            List<Point> result,
            Predicate<CellType> condition) {
        for (List<Integer> dir : directions) {
            Point neighbor = new Point(current.row() + dir.get(0), current.col() + dir.get(1));
            if (neighbor.isInBounds(maze.getHeight(), maze.getWidth())
                    && condition.test(maze.cells()[neighbor.row()][neighbor.col()])) {
                result.add(neighbor);
            }
        }
    }

    public static int selectMiddle(int firstCoordinate, int secondCoordinate) {
        return firstCoordinate + (secondCoordinate - firstCoordinate) / 2;
    }
}
