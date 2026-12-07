package hu.rushhour.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Immutable board state: dimensions, vehicles and the exits of the hero cars.
 *
 * <p>All rules about sliding live here. Applying a move never mutates the board, it returns a new one.
 * A hero car that leaves the board is removed from the returned board.
 */
public final class Board {

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles;
    private final Map<Character, Direction> exits;
    private final Map<Position, Character> occupied;

    /**
     * Creates a validated board.
     *
     * @param rows     number of rows
     * @param cols     number of columns
     * @param vehicles vehicles on the board
     * @param exits    exit direction per hero car id
     */
    public Board(int rows, int cols, Collection<Vehicle> vehicles, Map<Character, Direction> exits) {
        if (rows < 1 || cols < 1) {
            throw new IllegalArgumentException("Board must have at least one row and one column");
        }
        Map<Character, Vehicle> byId = new TreeMap<>();
        Map<Position, Character> occupancy = new HashMap<>();
        for (Vehicle vehicle : vehicles) {
            if (byId.put(vehicle.id(), vehicle) != null) {
                throw new IllegalArgumentException("Duplicate vehicle id: " + vehicle.id());
            }
            for (Position cell : vehicle.cells()) {
                if (!inside(cell, rows, cols)) {
                    throw new IllegalArgumentException("Vehicle " + vehicle.id() + " leaves the board at " + cell);
                }
                if (occupancy.put(cell, vehicle.id()) != null) {
                    throw new IllegalArgumentException("Vehicles overlap at " + cell);
                }
            }
        }
        for (Map.Entry<Character, Direction> exit : exits.entrySet()) {
            Vehicle hero = byId.get(exit.getKey());
            if (hero != null && hero.orientation() != exit.getValue().orientation()) {
                throw new IllegalArgumentException(
                        "Exit " + exit.getValue() + " does not fit the axis of vehicle " + exit.getKey());
            }
        }
        this.rows = rows;
        this.cols = cols;
        this.vehicles = Collections.unmodifiableMap(byId);
        this.exits = Map.copyOf(exits);
        this.occupied = Map.copyOf(occupancy);
    }

    private static boolean inside(Position p, int rows, int cols) {
        return p.row() >= 0 && p.row() < rows && p.col() >= 0 && p.col() < cols;
    }

    public int rows() {
        return rows;
    }

    public int cols() {
        return cols;
    }

    public Collection<Vehicle> vehicles() {
        return vehicles.values();
    }

    public Map<Character, Direction> exits() {
        return exits;
    }

    public Optional<Vehicle> vehicle(char id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    /**
     * Tells whether a cell is on the board and not occupied.
     *
     * @param position the cell
     * @return true if free
     */
    public boolean isFree(Position position) {
        return inside(position, rows, cols) && !occupied.containsKey(position);
    }

    /**
     * Counts the consecutive free cells in front of a vehicle.
     *
     * @param id        vehicle id
     * @param direction direction to look at; a direction off the vehicle's axis yields 0
     * @return number of cells the vehicle can slide without leaving the board
     */
    public int freeSteps(char id, Direction direction) {
        Vehicle vehicle = vehicles.get(id);
        if (vehicle == null || vehicle.orientation() != direction.orientation()) {
            return 0;
        }
        Position cursor = vehicle.leadingCell(direction);
        int free = 0;
        while (isFree(cursor = cursor.moved(direction.rowDelta(), direction.colDelta()))) {
            free++;
        }
        return free;
    }

    private int distanceToEdge(Vehicle vehicle, Direction direction) {
        Position lead = vehicle.leadingCell(direction);
        return switch (direction) {
            case UP -> lead.row();
            case DOWN -> rows - 1 - lead.row();
            case LEFT -> lead.col();
            case RIGHT -> cols - 1 - lead.col();
        };
    }

    /**
     * Checks a move on behalf of the player whose hero car is {@code actorHero}. Anybody may slide any
     * vehicle, but only the owner of a hero car may lead it out through its exit.
     *
     * @param move      the move
     * @param actorHero hero car id of the acting player
     * @return true if the move is legal
     */
    public boolean isLegal(Move move, char actorHero) {
        Vehicle vehicle = vehicles.get(move.vehicleId());
        if (vehicle == null || vehicle.orientation() != move.direction().orientation()) {
            return false;
        }
        int free = freeSteps(vehicle.id(), move.direction());
        if (move.steps() <= free) {
            return true;
        }
        return canLeave(vehicle, move.direction(), free, actorHero)
                && move.steps() <= free + vehicle.length();
    }

    private boolean canLeave(Vehicle vehicle, Direction direction, int free, char actorHero) {
        return vehicle.id() == actorHero
                && exits.get(vehicle.id()) == direction
                && free == distanceToEdge(vehicle, direction);
    }

    /**
     * Applies a move and returns the resulting board.
     *
     * @param move      the move
     * @param actorHero hero car id of the acting player
     * @return the new board
     * @throws IllegalArgumentException if the move is not legal
     */
    public Board apply(Move move, char actorHero) {
        if (!isLegal(move, actorHero)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        Vehicle vehicle = vehicles.get(move.vehicleId());
        boolean leaves = move.steps() > freeSteps(vehicle.id(), move.direction());
        List<Vehicle> next = new ArrayList<>();
        for (Vehicle other : vehicles.values()) {
            if (other.id() != vehicle.id()) {
                next.add(other);
            } else if (!leaves) {
                next.add(vehicle.shifted(move.direction(), move.steps()));
            }
        }
        return new Board(rows, cols, next, exits);
    }

    /**
     * Lists every legal move of one vehicle.
     *
     * @param id        vehicle id
     * @param actorHero hero car id of the acting player
     * @return the legal moves, possibly empty
     */
    public List<Move> legalMoves(char id, char actorHero) {
        Vehicle vehicle = vehicles.get(id);
        List<Move> result = new ArrayList<>();
        if (vehicle == null) {
            return result;
        }
        for (Direction direction : Direction.values()) {
            if (direction.orientation() != vehicle.orientation()) {
                continue;
            }
            int free = freeSteps(id, direction);
            for (int steps = 1; steps <= free; steps++) {
                result.add(new Move(id, direction, steps));
            }
            if (canLeave(vehicle, direction, free, actorHero)) {
                for (int steps = free + 1; steps <= free + vehicle.length(); steps++) {
                    result.add(new Move(id, direction, steps));
                }
            }
        }
        return result;
    }

    /**
     * Lists every legal move of every vehicle.
     *
     * @param actorHero hero car id of the acting player
     * @return the legal moves, possibly empty
     */
    public List<Move> legalMoves(char actorHero) {
        List<Move> result = new ArrayList<>();
        for (char id : vehicles.keySet()) {
            result.addAll(legalMoves(id, actorHero));
        }
        return result;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Board board)) {
            return false;
        }
        return rows == board.rows && cols == board.cols
                && vehicles.equals(board.vehicles) && exits.equals(board.exits);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles, exits);
    }

    @Override
    public String toString() {
        return "Board[rows=" + rows + ", cols=" + cols + ", vehicles=" + vehicles.values()
                + ", exits=" + new TreeMap<>(exits) + "]";
    }
}
