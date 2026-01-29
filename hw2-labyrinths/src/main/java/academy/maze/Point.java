package academy.maze;

/**
 * Координаты точки
 *
 * @param row
 * @param col
 */
public record Point(int row, int col) {

    public static Point fromString(String str) {
        String[] parts = str.split(",");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid point format: " + str + ", expected format: x,y");
        }
        try {
            int row = Integer.parseInt(parts[0]);
            int col = Integer.parseInt(parts[1]);
            return new Point(row, col);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid point format: " + str + ", expected format: x,y");
        }
    }

    public boolean isInBounds(int maxRow, int maxCol) {
        return row > 0 && row < maxRow - 1 && col > 0 && col < maxCol - 1;
    }
}
