package hu.rushhour.domain;

/** A sliding direction together with the axis it belongs to. */
public enum Direction {
    UP(-1, 0, Orientation.VERTICAL, 'U'),
    DOWN(1, 0, Orientation.VERTICAL, 'D'),
    LEFT(0, -1, Orientation.HORIZONTAL, 'L'),
    RIGHT(0, 1, Orientation.HORIZONTAL, 'R');

    private final int rowDelta;
    private final int colDelta;
    private final Orientation orientation;
    private final char symbol;

    Direction(int rowDelta, int colDelta, Orientation orientation, char symbol) {
        this.rowDelta = rowDelta;
        this.colDelta = colDelta;
        this.orientation = orientation;
        this.symbol = symbol;
    }

    public int rowDelta() {
        return rowDelta;
    }

    public int colDelta() {
        return colDelta;
    }

    public Orientation orientation() {
        return orientation;
    }

    public char symbol() {
        return symbol;
    }

    /**
     * Resolves a direction from its one letter symbol (U, D, L, R), case-insensitive.
     *
     * @param symbol the symbol
     * @return the matching direction
     * @throws IllegalArgumentException if the symbol is unknown
     */
    public static Direction fromSymbol(char symbol) {
        char upper = Character.toUpperCase(symbol);
        for (Direction direction : values()) {
            if (direction.symbol == upper) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Unknown direction '" + symbol + "', expected one of U, D, L, R");
    }
}
