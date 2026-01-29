package academy.algorithm.solver;

import static academy.algorithm.DirectionsUtil.DIRECTIONS;
import static academy.algorithm.DirectionsUtil.addNeighborsMatching;

import academy.algorithm.NoPathFoundException;
import academy.maze.CellType;
import academy.maze.Maze;
import academy.maze.Path;
import academy.maze.Point;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** Abstract base class for Dijkstra-like pathfinding algorithms. */
public abstract class AbstractDijkstraSolver implements Solver {

    /**
     * Solves a maze from a start point to an end point using a priority queue based algorithm.
     *
     * @param maze the maze to solve
     * @param start the start point
     * @param end the end point
     * @return the path from start to end
     * @throws NoPathFoundException if no path exists
     */
    @Override
    public Path solve(Maze maze, Point start, Point end) {
        int nodeCounter = 0;

        PriorityQueue<Node> open = new PriorityQueue<>(
                Comparator.comparingInt((Node n) -> n.heuristicFunction).thenComparingInt(n -> n.insertionOrder));
        Map<Point, Integer> dists = new HashMap<>();
        Map<Point, Point> previous = new HashMap<>();

        dists.put(start, 0);
        open.add(new Node(start, 0, heuristic(start, end), nodeCounter++));

        while (!open.isEmpty()) {
            Node current = open.poll();

            if (current.point.equals(end)) {
                return new Path(reconstructPath(previous, current.point));
            }

            List<Point> neighbors = new ArrayList<>();
            addNeighborsMatching(current.point, maze, DIRECTIONS, neighbors, cell -> cell != CellType.WALL);

            for (Point neighbor : neighbors) {
                int newDist = current.distance + 1;
                if (newDist < dists.getOrDefault(neighbor, Integer.MAX_VALUE)) {
                    previous.put(neighbor, current.point);
                    dists.put(neighbor, newDist);
                    open.add(new Node(neighbor, newDist, newDist + heuristic(neighbor, end), nodeCounter++));
                }
            }
        }

        throw new NoPathFoundException("Path from " + start + " to " + end + " not found");
    }

    /**
     * Reconstructs the path from the end point to the start using a map of previous points.
     *
     * @param cameFrom map of points to their predecessor
     * @param current current point to start reconstruction from
     * @return list of points representing the path
     */
    private List<Point> reconstructPath(Map<Point, Point> cameFrom, Point current) {
        List<Point> path = new ArrayList<>();
        while (current != null) {
            path.addFirst(current);
            current = cameFrom.get(current);
        }
        return path;
    }

    protected abstract int heuristic(Point a, Point b);

    private record Node(Point point, int distance, int heuristicFunction, int insertionOrder) {}
}
