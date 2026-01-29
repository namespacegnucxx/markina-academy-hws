package academy.algorithm.generator;

import academy.maze.CellType;
import academy.maze.Maze;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Maze generator using the Sidewinder algorithm. */
public class SidewinderGenerator implements Generator {

    private final Random RANDOM;

    public SidewinderGenerator(Random random) {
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

        for (int row = 1; row < height; row += 2) {
            List<Integer> currentHorizontal = new ArrayList<>();
            for (int col = 1; col < width; col += 2) {
                maze.cells()[row][col] = CellType.PATH;
                currentHorizontal.add(col);

                boolean rightBoundary = col + 2 >= width;
                boolean upBoundary = row - 2 < 0;

                boolean goRight = !rightBoundary && (RANDOM.nextBoolean() || upBoundary);
                if (goRight) {
                    maze.cells()[row][col + 1] = CellType.PATH;
                } else {
                    int member = currentHorizontal.get(RANDOM.nextInt(currentHorizontal.size()));
                    if (!upBoundary) {
                        maze.cells()[row - 1][member] = CellType.PATH;
                    }
                    currentHorizontal.clear();
                }
            }
        }

        return maze;
    }
}
