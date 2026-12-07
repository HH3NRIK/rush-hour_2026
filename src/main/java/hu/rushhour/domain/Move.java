package hu.rushhour.domain;

import java.util.Objects;

/**
 * A request to slide one vehicle a number of cells in a direction.
 *
 * @param vehicleId id of the vehicle
 * @param direction direction to slide
 * @param steps     number of cells, at least 1
 */
public record Move(char vehicleId, Direction direction, int steps) {

    /** Validates the invariants of the value object. */
    public Move {
        Objects.requireNonNull(direction, "direction");
        if (steps < 1) {
            throw new IllegalArgumentException("A move must slide at least one cell: " + steps);
        }
    }
}
