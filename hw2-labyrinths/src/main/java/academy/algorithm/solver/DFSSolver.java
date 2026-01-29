package academy.algorithm.solver;

import static academy.algorithm.DirectionsUtil.DIRECTIONS;
import static academy.algorithm.DirectionsUtil.addNeighborsMatching;

import academy.algorithm.NoPathFoundException;
import academy.maze.CellType;
import academy.maze.Maze;
import academy.maze.Path;
import academy.maze.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Depth-First Search (DFS) solver for mazes. */
public class DFSSolver implements Solver {

    /**
     * Solves the maze using DFS.
     *
     * @param maze the maze to solve
     * @param start starting point
     * @param end ending point
     * @return a {@link Path} representing the sequence of points from start to end
     * @throws NoPathFoundException if no path exists between start and end
     */
    @Override
    public Path solve(Maze maze, Point start, Point end) {
        Deque<Point> stack = new ArrayDeque<>();
        Set<Point> visited = new HashSet<>();

        stack.push(start);
        visited.add(start);

        while (!stack.isEmpty()) {
            Point current = stack.peek();

            if (current.equals(end)) {
                List<Point> path = new ArrayList<>(stack);
                Collections.reverse(path);
                return new Path(path);
            }

            List<Point> neighbors = new ArrayList<>();
            addNeighborsMatching(current, maze, DIRECTIONS, neighbors, cell -> cell != CellType.WALL);

            boolean foundUnvisited = false;
            for (Point neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    stack.push(neighbor);
                    foundUnvisited = true;
                    break;
                }
            }

            if (!foundUnvisited) {
                stack.pop();
            }
        }

        throw new NoPathFoundException("Path from " + start + " to " + end + " not found");
    }
}
