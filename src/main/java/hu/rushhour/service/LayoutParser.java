package hu.rushhour.service;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Orientation;
import hu.rushhour.domain.Player;
import hu.rushhour.domain.Position;
import hu.rushhour.domain.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Parses the text layout format:
 * <pre>
 * # comment
 * EXIT A RIGHT
 * EXIT B LEFT
 * AA....
 * ....BB
 * </pre>
 * Grid rows consist of '.' (empty) and upper case letters (vehicle cells). The vehicle geometry is derived
 * from the cells, so the grid is the single source of truth.
 */
public final class LayoutParser {

    private static final char EMPTY = '.';

    /**
     * Parses the given lines into a board.
     *
     * @param lines the layout lines
     * @return the board
     * @throws LayoutException if the layout is malformed or breaks a game rule
     */
    public Board parse(List<String> lines) {
        Map<Character, Direction> exits = new TreeMap<>();
        List<String> grid = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.regionMatches(true, 0, "EXIT ", 0, 5)) {
                parseExit(line, exits);
            } else {
                grid.add(line);
            }
        }
        if (grid.isEmpty()) {
            throw new LayoutException("The layout contains no grid rows");
        }
        Map<Character, List<Position>> cells = readCells(grid);
        List<Vehicle> vehicles = new ArrayList<>();
        for (Map.Entry<Character, List<Position>> entry : cells.entrySet()) {
            vehicles.add(toVehicle(entry.getKey(), entry.getValue()));
        }
        for (char hero : new char[] {Player.FIRST_HERO, Player.SECOND_HERO}) {
            if (!cells.containsKey(hero)) {
                throw new LayoutException("Hero car " + hero + " is missing");
            }
            if (!exits.containsKey(hero)) {
                throw new LayoutException("No EXIT line for hero car " + hero);
            }
        }
        try {
            return new Board(grid.size(), grid.get(0).length(), vehicles, exits);
        } catch (IllegalArgumentException e) {
            throw new LayoutException(e.getMessage(), e);
        }
    }

    private void parseExit(String line, Map<Character, Direction> exits) {
        String[] tokens = line.split("\\s+");
        if (tokens.length != 3 || tokens[1].length() != 1) {
            throw new LayoutException("Bad EXIT line: " + line);
        }
        try {
            exits.put(Character.toUpperCase(tokens[1].charAt(0)),
                    Direction.valueOf(tokens[2].toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            throw new LayoutException("Bad exit direction in line: " + line, e);
        }
    }

    private Map<Character, List<Position>> readCells(List<String> grid) {
        int cols = grid.get(0).length();
        Map<Character, List<Position>> cells = new TreeMap<>();
        for (int row = 0; row < grid.size(); row++) {
            String text = grid.get(row);
            if (text.length() != cols) {
                throw new LayoutException("Row " + (row + 1) + " has " + text.length()
                        + " cells instead of " + cols);
            }
            for (int col = 0; col < cols; col++) {
                char symbol = text.charAt(col);
                if (symbol == EMPTY) {
                    continue;
                }
                if (symbol < 'A' || symbol > 'Z') {
                    throw new LayoutException("Invalid character '" + symbol + "' in row " + (row + 1));
                }
                cells.computeIfAbsent(symbol, key -> new ArrayList<>()).add(new Position(row, col));
            }
        }
        return cells;
    }

    private Vehicle toVehicle(char id, List<Position> positions) {
        int length = positions.size();
        if (length < Vehicle.MIN_LENGTH || length > Vehicle.MAX_LENGTH) {
            throw new LayoutException("Vehicle " + id + " must have 2 or 3 cells, found " + length);
        }
        Position first = positions.get(0);
        boolean horizontal = true;
        boolean vertical = true;
        for (int i = 0; i < length; i++) {
            Position p = positions.get(i);
            horizontal &= p.row() == first.row() && p.col() == first.col() + i;
            vertical &= p.col() == first.col() && p.row() == first.row() + i;
        }
        if (!horizontal && !vertical) {
            throw new LayoutException("Cells of vehicle " + id + " are not one straight line");
        }
        return new Vehicle(id, first, length, horizontal ? Orientation.HORIZONTAL : Orientation.VERTICAL);
    }
}
