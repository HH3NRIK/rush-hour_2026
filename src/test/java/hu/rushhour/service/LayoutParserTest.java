package hu.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Orientation;
import hu.rushhour.domain.Position;
import hu.rushhour.domain.Vehicle;
import java.util.List;
import org.junit.jupiter.api.Test;

class LayoutParserTest {

    private final LayoutParser parser = new LayoutParser();

    @Test
    void parsesGridCommentsAndExits() {
        Board board = parser.parse(List.of(
                "# a comment", "", "EXIT A RIGHT", "exit b left",
                "AAC...", "..C...", "...BB."));
        assertEquals(3, board.rows());
        assertEquals(6, board.cols());
        assertEquals(Direction.LEFT, board.exits().get('B'));
        Vehicle c = board.vehicle('C').orElseThrow();
        assertEquals(Orientation.VERTICAL, c.orientation());
        assertEquals(new Position(0, 2), c.origin());
        assertEquals(2, c.length());
        assertEquals(Orientation.HORIZONTAL, board.vehicle('A').orElseThrow().orientation());
    }

    @Test
    void defaultLayoutIsValid() {
        Board board = new LayoutLoader().defaultBoard();
        assertEquals(6, board.rows());
        assertEquals(12, board.cols());
        assertEquals(9, board.vehicles().size());
    }

    @Test
    void rejectsBrokenLayouts() {
        assertInvalid(List.of("EXIT A RIGHT", "EXIT B LEFT"));
        assertInvalid(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA..", "...BB"));
        assertInvalid(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA.#", "..BB"));
        assertInvalid(List.of("EXIT A RIGHT", "AA..", "..BB"));
        assertInvalid(List.of("EXIT B LEFT", "AA..", "..BB"));
        assertInvalid(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA..", "...."));
        assertInvalid(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA.A", "..BB"));
        assertInvalid(List.of("EXIT A RIGHT", "EXIT B LEFT", "AAAA", "BB.."));
        assertInvalid(List.of("EXIT A RIGHT", "EXIT B LEFT", "A.A.", "BB.."));
        assertInvalid(List.of("EXIT A", "EXIT B LEFT", "AA..", "..BB"));
        assertInvalid(List.of("EXIT A SIDEWAYS", "EXIT B LEFT", "AA..", "..BB"));
        assertInvalid(List.of("EXIT A UP", "EXIT B LEFT", "AA..", "..BB"));
        assertInvalid(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA..", "..BC"));
    }

    private void assertInvalid(List<String> lines) {
        assertThrows(LayoutException.class, () -> parser.parse(lines));
    }
}
