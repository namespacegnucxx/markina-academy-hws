package academy.algorithm.generator;

import academy.maze.CellType;
import academy.maze.Maze;
import academy.maze.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Maze generator using Kruskal's algorithm. */
public class KruskalGenerator implements Generator {

    private final Random RANDOM;

    public KruskalGenerator(Random random) {
        this.RANDOM = random;
    }

    @Override
    public Maze generate(int height, int width) {
        Maze maze = new Maze(height, width);

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                maze.cells()[r][c] = CellType.WALL;
            }
        }

        int id = 0;
        int[][] cellIds = new int[height][width];
        for (int r = 1; r < height; r += 2) {
            for (int c = 1; c < width; c += 2) {
                maze.cells()[r][c] = CellType.PATH;
                cellIds[r][c] = id++;
            }
        }

        List<Point> walls = new ArrayList<>();
        for (int r = 1; r < height; r += 2) {
            for (int c = 1; c < width; c += 2) {
                if (r + 2 < height) walls.add(new Point(r + 1, c));
                if (c + 2 < width) walls.add(new Point(r, c + 1));
            }
        }

        Collections.shuffle(walls, RANDOM);

        for (Point wall : walls) {
            Point a, b;
            if (wall.row() % 2 == 0) {
                a = new Point(wall.row() - 1, wall.col());
                b = new Point(wall.row() + 1, wall.col());
            } else {
                a = new Point(wall.row(), wall.col() - 1);
                b = new Point(wall.row(), wall.col() + 1);
            }

            if (cellIds[a.row()][a.col()] != cellIds[b.row()][b.col()]) {
                maze.cells()[wall.row()][wall.col()] = CellType.PATH;

                int oldId = cellIds[b.row()][b.col()];
                int newId = cellIds[a.row()][a.col()];

                for (int row = 1; row < height; row += 2) {
                    for (int col = 1; col < width; col += 2) {
                        if (cellIds[row][col] == oldId) {
                            cellIds[row][col] = newId;
                        }
                    }
                }
            }
        }

        return maze;
    }
}
