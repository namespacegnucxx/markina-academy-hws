package academy.algorithm.generator;

import static academy.algorithm.DirectionsUtil.DIRECTIONS;
import static academy.algorithm.DirectionsUtil.addNeighborsMatching;

import academy.maze.CellType;
import academy.maze.Maze;
import academy.maze.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PrimGenerator implements Generator {
    private final Random RANDOM;

    public PrimGenerator(Random random) {
        this.RANDOM = random;
    }

    @Override
    public Maze generate(int height, int width) {
        Maze maze = new Maze(height, width);

        int startX = 1;
        int startY = 1;
        maze.cells()[startY][startX] = CellType.PATH;

        List<Point> walls = new ArrayList<>();

        addNeighborsMatching(new Point(startX, startY), maze, DIRECTIONS, walls, cell -> cell == CellType.WALL);

        while (!walls.isEmpty()) {
            Point wall = walls.remove(RANDOM.nextInt(walls.size()));

            List<Point> pathNeighbors = new ArrayList<>();
            addNeighborsMatching(wall, maze, DIRECTIONS, pathNeighbors, cell -> cell == CellType.PATH);

            if (pathNeighbors.size() == 1) {
                maze.cells()[wall.row()][wall.col()] = CellType.PATH;
                addNeighborsMatching(wall, maze, DIRECTIONS, walls, cell -> cell == CellType.WALL);
            }
        }

        return maze;
    }
}
