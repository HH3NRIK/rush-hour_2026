package hu.rushhour.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutable one dimensional vehicle. {@code origin} is the top-left cell it occupies.
 *
 * @param id          identifier, an upper case letter A-Z
 * @param origin      top-left cell
 * @param length      number of cells (2 or 3)
 * @param orientation axis the vehicle slides along
 */
public record Vehicle(char id, Position origin, int length, Orientation orientation) {

    public static final int MIN_LENGTH = 2;
    public static final int MAX_LENGTH = 3;

    /** Validates the invariants of the value object. */
    public Vehicle {
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(orientation, "orientation");
        if (id < 'A' || id > 'Z') {
            throw new IllegalArgumentException("Vehicle id must be a letter A-Z: " + id);
        }
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalArgumentException("Vehicle length must be 2 or 3: " + length);
        }
    }

    /**
     * Returns every cell occupied by this vehicle.
     *
     * @return an immutable list of positions
     */
    public List<Position> cells() {
        List<Position> result = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            result.add(orientation == Orientation.HORIZONTAL ? origin.moved(0, i) : origin.moved(i, 0));
        }
        return List.copyOf(result);
    }

    /**
     * Returns the cell at the front of the vehicle when it slides in the given direction.
     *
     * @param direction sliding direction
     * @return the leading cell
     */
    public Position leadingCell(Direction direction) {
        return switch (direction) {
            case UP, LEFT -> origin;
            case DOWN -> origin.moved(length - 1, 0);
            case RIGHT -> origin.moved(0, length - 1);
        };
    }

    /**
     * Returns a copy of this vehicle slid along its axis.
     *
     * @param direction direction, must match the orientation
     * @param steps     number of cells
     * @return the moved vehicle
     */
    public Vehicle shifted(Direction direction, int steps) {
        if (direction.orientation() != orientation) {
            throw new IllegalArgumentException("Vehicle " + id + " cannot slide " + direction);
        }
        return new Vehicle(id, origin.moved(direction.rowDelta() * steps, direction.colDelta() * steps),
                length, orientation);
    }
}
