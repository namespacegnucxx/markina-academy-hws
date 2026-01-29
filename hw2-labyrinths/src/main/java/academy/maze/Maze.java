package academy.maze;

import static academy.maze.CellType.PATH;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

/**
 * Лабиринт.
 *
 * @param cells Массив ячеек лабиринта.
 */
public record Maze(CellType[][] cells) {

    public Maze(int height, int width) {
        this(initializeGrid(height, width));
    }

    /** Initializes the grid with all walls. */
    public static CellType[][] initializeGrid(int height, int width) {
        CellType[][] cells = new CellType[height][width];
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                cells[row][col] = CellType.WALL;
            }
        }
        return cells;
    }

    /**
     * Reads a maze from a file.
     *
     * @param file the file containing the maze
     * @return a Maze object parsed from the file
     * @throws IOException if the file does not exist or cannot be read
     * @throws IllegalArgumentException if the file contents are invalid
     */
    public static Maze fromFile(File file) throws IOException {
        if (!file.exists()) {
            throw new IOException("File does not exist: " + file.getPath());
        }
        if (!file.canRead()) {
            throw new IOException("Cannot read file: " + file.getPath());
        }

        List<String> lines = Files.readAllLines(file.toPath());
        return parseLines(lines);
    }

    /**
     * Parses maze lines into a Maze object.
     *
     * @param lines the lines representing the maze
     * @return a Maze object
     * @throws IllegalArgumentException if lines are empty, of unequal length, or maze is unbounded, or there are
     *     illegal symbols
     */
    private static Maze parseLines(List<String> lines) throws IllegalArgumentException {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Maze file is empty");
        }

        int height = lines.size();
        int width = lines.getFirst().length();
        CellType[][] cells = new CellType[height][width];

        for (int row = 0; row < height; row++) {
            String line = lines.get(row);
            if (line.length() != width) {
                throw new IllegalArgumentException("All maze rows must have same length");
            }

            for (int col = 0; col < width; col++) {
                cells[row][col] = CellType.fromSymbol(line.charAt(col));
                if ((row == 0 || row == height - 1 || col == 0 || col == width - 1) && cells[row][col] == PATH) {
                    throw new IllegalArgumentException("Maze must be bounded by walls");
                }
            }
        }

        return new Maze(cells);
    }

    /** Returns the height of the maze. */
    public int getHeight() {
        return cells.length;
    }

    /** Returns the width of the maze. */
    public int getWidth() {
        return cells[0].length;
    }

    /** Returns the type of the cell at the specified position. */
    public CellType getCell(int row, int col) {
        return cells[row][col];
    }

    /** Checks whether a given point is within maze bounds and is a path cell. */
    public boolean isValidPosition(Point point) {
        return point.isInBounds(getHeight(), getWidth()) && cells[point.row()][point.col()] == PATH;
    }

    private StringBuilder[] getMatrix() {
        int height = cells.length;
        int width = cells[0].length;
        StringBuilder[] matrix = new StringBuilder[height];

        for (int row = 0; row < height; row++) {
            StringBuilder sb = new StringBuilder(width);
            for (int col = 0; col < width; col++) {
                sb.append(cells[row][col].getSymbol());
            }
            matrix[row] = sb;
        }

        return matrix;
    }

    /**
     * Converts the maze into a string representation using symbols of cell types.
     *
     * @return string representation of the maze
     */
    @Override
    public String toString() {
        return fromMatrix(getMatrix());
    }

    private String fromMatrix(StringBuilder[] matrix) {
        StringBuilder sb = new StringBuilder();
        for (StringBuilder row : matrix) {
            sb.append(row).append('\n');
        }
        return sb.toString();
    }

    /**
     * Returns a string representation of the maze with a path overlayed.
     *
     * <p>The path is marked with '.' characters, start point with 'O' and end point with 'X'.
     *
     * @param path the {@link Path} to overlay on the maze
     * @return string representation of the maze with the path
     */
    public String withPath(Path path) {
        StringBuilder[] matrix = getMatrix();
        for (Point point : path.points()) {
            matrix[point.row()].setCharAt(point.col(), '.');
        }
        Point start = path.points().getFirst();
        Point end = path.points().getLast();
        matrix[start.row()].setCharAt(start.col(), 'O');
        matrix[end.row()].setCharAt(end.col(), 'X');
        return fromMatrix(matrix);
    }
}
