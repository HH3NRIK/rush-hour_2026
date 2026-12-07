package hu.rushhour.domain;

/**
 * Immutable board coordinate (zero based). The internal coordinate system is independent of how it is displayed.
 *
 * @param row zero based row index
 * @param col zero based column index
 */
public record Position(int row, int col) {

    /**
     * Returns a new position shifted by the given deltas.
     *
     * @param rowDelta row offset
     * @param colDelta column offset
     * @return the shifted position
     */
    public Position moved(int rowDelta, int colDelta) {
        return new Position(row + rowDelta, col + colDelta);
    }
}
