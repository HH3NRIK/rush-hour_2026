package hu.rushhour.ui;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Move;
import hu.rushhour.domain.Position;
import hu.rushhour.domain.Vehicle;
import hu.rushhour.persistence.HighScoreEntry;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Renders the game to a text stream. Rendering is separate from the internal coordinate system. */
public final class ConsoleView {

    private static final String LEFT_MARGIN = "      ";

    private final PrintStream out;

    /**
     * Creates the view.
     *
     * @param out the target stream
     */
    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    public void println(String text) {
        out.println(text);
    }

    public void print(String text) {
        out.print(text);
        out.flush();
    }

    /**
     * Draws the board; the exits of the hero cars are marked on the border (&gt;A, &lt;B, ^A, vA).
     *
     * @param board the board
     * @return the multi-line drawing
     */
    public String renderBoard(Board board) {
        char[][] grid = new char[board.rows()][board.cols()];
        for (char[] line : grid) {
            Arrays.fill(line, '.');
        }
        for (Vehicle vehicle : board.vehicles()) {
            for (Position cell : vehicle.cells()) {
                grid[cell.row()][cell.col()] = vehicle.id();
            }
        }
        String[] left = blanks(board.rows());
        String[] right = blanks(board.rows());
        String[] top = blanks(board.cols());
        String[] bottom = blanks(board.cols());
        for (Map.Entry<Character, Direction> exit : board.exits().entrySet()) {
            Optional<Vehicle> hero = board.vehicle(exit.getKey());
            if (hero.isEmpty()) {
                continue;
            }
            Position at = hero.get().origin();
            switch (exit.getValue()) {
                case LEFT -> left[at.row()] = "<" + exit.getKey();
                case RIGHT -> right[at.row()] = ">" + exit.getKey();
                case UP -> top[at.col()] = "^" + exit.getKey();
                case DOWN -> bottom[at.col()] = "v" + exit.getKey();
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append(LEFT_MARGIN);
        for (int col = 0; col < board.cols(); col++) {
            sb.append(String.format("%3d", col + 1));
        }
        sb.append('\n');
        appendMarks(sb, top);
        for (int row = 0; row < board.rows(); row++) {
            sb.append(String.format("%-3s%2d ", left[row], row + 1));
            for (int col = 0; col < board.cols(); col++) {
                sb.append(String.format("%3c", grid[row][col]));
            }
            sb.append(' ').append(right[row]).append('\n');
        }
        appendMarks(sb, bottom);
        return sb.toString().stripTrailing();
    }

    private static String[] blanks(int size) {
        String[] result = new String[size];
        Arrays.fill(result, "");
        return result;
    }

    private static void appendMarks(StringBuilder sb, String[] marks) {
        if (Arrays.stream(marks).allMatch(String::isEmpty)) {
            return;
        }
        sb.append(LEFT_MARGIN);
        for (String mark : marks) {
            sb.append(String.format("%3s", mark));
        }
        sb.append('\n');
    }

    /**
     * Draws the high score table.
     *
     * @param entries rows, best first
     * @return the multi-line table
     */
    public String renderHighScores(List<HighScoreEntry> entries) {
        StringBuilder sb = new StringBuilder("=== HIGH SCORES ===\n");
        if (entries.isEmpty()) {
            return sb.append("(no games won yet)").toString();
        }
        sb.append(String.format("%2s  %-20s %5s%n", "#", "Name", "Wins"));
        int rank = 1;
        for (HighScoreEntry entry : entries) {
            sb.append(String.format("%2d  %-20s %5d%n", rank++, entry.name(), entry.wins()));
        }
        return sb.toString().stripTrailing();
    }

    /**
     * Formats a move the way the player types it.
     *
     * @param move the move
     * @return for example {@code "B L 2"}
     */
    public String describe(Move move) {
        return move.vehicleId() + " " + move.direction().symbol() + " " + move.steps();
    }

    /**
     * Returns the help text.
     *
     * @return the help text
     */
    public String helpText() {
        return String.join("\n",
                "Slide any vehicle along its axis over free cells: <vehicle> <U|D|L|R> <steps>, e.g. 'A R 2'.",
                "Only you can lead your own hero car out through its exit (the >A / <B marks on the border).",
                "Other commands: save, help, quit.");
    }
}
