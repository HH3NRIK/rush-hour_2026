package hu.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Move;
import hu.rushhour.domain.Orientation;
import hu.rushhour.domain.Position;
import hu.rushhour.domain.Vehicle;
import hu.rushhour.persistence.HighScoreEntry;
import hu.rushhour.service.LayoutParser;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ConsoleViewTest {

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final ConsoleView view = new ConsoleView(new PrintStream(bytes, true));

    @Test
    void drawsVehiclesAndHorizontalExits() {
        Board board = new LayoutParser().parse(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA.C", "...C", "BB.."));
        String text = view.renderBoard(board);
        assertTrue(text.contains("A  A  .  C >A"));
        assertTrue(text.contains("<B"));
        assertTrue(text.contains("  1  2  3  4"));
    }

    @Test
    void marksVerticalExitsAboveAndBelow() {
        Board board = new Board(4, 3,
                List.of(new Vehicle('A', new Position(2, 0), 2, Orientation.VERTICAL),
                        new Vehicle('B', new Position(0, 2), 2, Orientation.VERTICAL)),
                Map.of('A', Direction.DOWN, 'B', Direction.UP));
        String text = view.renderBoard(board);
        assertTrue(text.contains("^B"));
        assertTrue(text.contains("vA"));
    }

    @Test
    void doesNotMarkTheExitOfACarThatAlreadyLeft() {
        Board board = new LayoutParser().parse(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA..", "..BB"));
        Board after = board.apply(new Move('A', Direction.RIGHT, 4), 'A');
        assertTrue(!view.renderBoard(after).contains(">A"));
    }

    @Test
    void drawsTheHighScoreTable() {
        String empty = view.renderHighScores(List.of());
        assertTrue(empty.contains("no games won yet"));
        String table = view.renderHighScores(List.of(new HighScoreEntry("Alice", 3), new HighScoreEntry("Bob", 1)));
        assertTrue(table.contains("HIGH SCORES"));
        assertTrue(table.contains("Alice"));
        assertTrue(table.contains("Bob"));
    }

    @Test
    void describesMovesAndPrints() {
        assertEquals("B L 2", view.describe(new Move('B', Direction.LEFT, 2)));
        view.println("line");
        view.print("tail");
        assertTrue(bytes.toString().contains("line"));
        assertTrue(bytes.toString().endsWith("tail"));
        assertTrue(view.helpText().contains("save"));
    }
}
