package academy.algorithm.solver;

import academy.maze.Point;

/**
 * A* solver for mazes.
 *
 * <p>Extends {@link AbstractDijkstraSolver} with Manhattan distance heuristic to guide the search towards the end point
 * efficiently.
 */
public class AStarSolver extends AbstractDijkstraSolver {
    protected int heuristic(Point a, Point b) {
        return Math.abs(a.row() - b.row()) + Math.abs(a.col() - b.col());
    }
}
