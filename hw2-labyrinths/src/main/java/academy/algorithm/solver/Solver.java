package academy.algorithm.solver;

import academy.maze.Maze;
import academy.maze.Path;
import academy.maze.Point;

/** Решатель лабиринта */
public interface Solver {

    /**
     * Решение лабиринта. Если путь не найден, то возвращается путь с длиной 0.
     *
     * @param maze лабиринт.
     * @param start начальная точка.
     * @param end конечная точка.
     * @return путь в лабиринте.
     */
    Path solve(Maze maze, Point start, Point end);
}
