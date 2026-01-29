package academy.maze;

/** Тип ячейки в лабиринте. WALL - стена, PATH - свободная ячейка. */
public enum CellType {
    WALL('#'),
    PATH(' ');

    private final char symbol;

    CellType(char symbol) {
        this.symbol = symbol;
    }

    public static CellType fromSymbol(char symbol) {
        return switch (symbol) {
            case '#' -> WALL;
            case ' ' -> PATH;
            default -> throw new IllegalArgumentException("Unknown cell symbol: " + symbol);
        };
    }

    public char getSymbol() {
        return symbol;
    }
}
