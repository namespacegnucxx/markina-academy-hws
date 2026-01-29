package academy.algorithm.solver;

import academy.maze.Point;

/**
 * Breadth-First Search (BFS) solver for mazes.
 *
 * <p>Extends {@link AbstractDijkstraSolver} with zero heuristic, effectively performing BFS to find the shortest path.
 */
public class BFSSolver extends AbstractDijkstraSolver {
    protected int heuristic(Point a, Point b) {
        return 0;
    }
}
