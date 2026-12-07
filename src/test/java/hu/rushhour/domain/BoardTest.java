package hu.rushhour.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.rushhour.service.LayoutParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BoardTest {

    private static Board board(String... rows) {
        List<String> lines = new ArrayList<>(List.of("EXIT A RIGHT", "EXIT B LEFT"));
        lines.addAll(List.of(rows));
        return new LayoutParser().parse(lines);
    }

    private static Board fixture() {
        return board(
                "AA.C..",
                "...C..",
                "BB....");
    }

    @Test
    void countsFreeStepsInEveryDirection() {
        Board board = fixture();
        assertEquals(1, board.freeSteps('A', Direction.RIGHT));
        assertEquals(0, board.freeSteps('A', Direction.LEFT));
        assertEquals(0, board.freeSteps('A', Direction.UP));
        assertEquals(1, board.freeSteps('C', Direction.DOWN));
        assertEquals(0, board.freeSteps('C', Direction.UP));
        assertEquals(4, board.freeSteps('B', Direction.RIGHT));
        assertEquals(0, board.freeSteps('Z', Direction.RIGHT));
    }

    @Test
    void slidingMovesTheVehicleAndLeavesTheOriginalUntouched() {
        Board board = fixture();
        Board next = board.apply(new Move('A', Direction.RIGHT, 1), 'A');
        assertEquals(new Position(0, 1), next.vehicle('A').orElseThrow().origin());
        assertEquals(new Position(0, 0), board.vehicle('A').orElseThrow().origin());
        assertNotEquals(board, next);
    }

    @Test
    void longMovesAreAllowed() {
        Board next = fixture().apply(new Move('B', Direction.RIGHT, 4), 'A');
        assertEquals(new Position(2, 4), next.vehicle('B').orElseThrow().origin());
    }

    @Test
    void rejectsJumpingOverlapRotationAndUnknownVehicles() {
        Board board = fixture();
        assertFalse(board.isLegal(new Move('A', Direction.RIGHT, 2), 'A'));
        assertFalse(board.isLegal(new Move('A', Direction.DOWN, 1), 'A'));
        assertFalse(board.isLegal(new Move('Z', Direction.RIGHT, 1), 'A'));
        assertFalse(board.isLegal(new Move('C', Direction.UP, 1), 'A'));
        assertThrows(IllegalArgumentException.class,
                () -> board.apply(new Move('A', Direction.RIGHT, 2), 'A'));
    }

    @Test
    void anyPlayerMayMoveAnyVehicle() {
        Board board = fixture();
        assertTrue(board.isLegal(new Move('B', Direction.RIGHT, 1), 'A'));
        assertTrue(board.isLegal(new Move('A', Direction.RIGHT, 1), 'B'));
        assertTrue(board.isLegal(new Move('C', Direction.DOWN, 1), 'A'));
    }

    @Test
    void heroCarLeavesThroughItsExitAndIsRemoved() {
        Board board = fixture();
        assertTrue(board.isLegal(new Move('B', Direction.LEFT, 1), 'B'));
        assertTrue(board.isLegal(new Move('B', Direction.LEFT, 2), 'B'));
        assertFalse(board.isLegal(new Move('B', Direction.LEFT, 3), 'B'));
        Board next = board.apply(new Move('B', Direction.LEFT, 2), 'B');
        assertTrue(next.vehicle('B').isEmpty());
        assertTrue(board.vehicle('B').isPresent());
    }

    @Test
    void opponentCannotPushAHeroCarOutOfTheBoard() {
        assertFalse(fixture().isLegal(new Move('B', Direction.LEFT, 1), 'A'));
    }

    @Test
    void heroCarMustHaveAClearPathToLeave() {
        Board board = fixture();
        assertFalse(board.isLegal(new Move('A', Direction.RIGHT, 5), 'A'));
        Board clear = board.apply(new Move('C', Direction.DOWN, 1), 'A');
        assertTrue(clear.isLegal(new Move('A', Direction.RIGHT, 5), 'A'));
    }

    @Test
    void heroCarWithOpenRoadCanLeaveWithALongSlide() {
        Board board = board(
                "AA....",
                "......",
                "....BB");
        assertTrue(board.isLegal(new Move('A', Direction.RIGHT, 6), 'A'));
        assertTrue(board.apply(new Move('A', Direction.RIGHT, 6), 'A').vehicle('A').isEmpty());
        assertFalse(board.isLegal(new Move('A', Direction.RIGHT, 7), 'A'));
    }

    @Test
    void listsLegalMoves() {
        Board board = fixture();
        assertEquals(1, board.legalMoves('A', 'A').size());
        assertEquals(1, board.legalMoves('C', 'A').size());
        assertEquals(4, board.legalMoves('B', 'A').size());
        assertEquals(6, board.legalMoves('A').size());
        assertEquals(8, board.legalMoves('B').size());
        assertTrue(board.legalMoves('Z', 'A').isEmpty());
    }

    @Test
    void verticalHeroCarsAreSupported() {
        Board board = new Board(4, 3,
                List.of(new Vehicle('A', new Position(2, 0), 2, Orientation.VERTICAL),
                        new Vehicle('B', new Position(0, 2), 2, Orientation.VERTICAL)),
                Map.of('A', Direction.DOWN, 'B', Direction.UP));
        assertTrue(board.isLegal(new Move('A', Direction.DOWN, 2), 'A'));
        assertTrue(board.isLegal(new Move('B', Direction.UP, 2), 'B'));
        assertFalse(board.isLegal(new Move('B', Direction.UP, 3), 'B'));
    }

    @Test
    void constructorRejectsInvalidBoards() {
        Vehicle a = new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL);
        Vehicle overlapping = new Vehicle('B', new Position(0, 1), 2, Orientation.HORIZONTAL);
        Vehicle outside = new Vehicle('C', new Position(0, 5), 2, Orientation.HORIZONTAL);
        Vehicle duplicate = new Vehicle('A', new Position(1, 0), 2, Orientation.HORIZONTAL);
        Map<Character, Direction> noExits = Map.of();
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 3, List.of(), noExits));
        assertThrows(IllegalArgumentException.class, () -> new Board(2, 6, List.of(a, overlapping), noExits));
        assertThrows(IllegalArgumentException.class, () -> new Board(2, 6, List.of(outside), noExits));
        assertThrows(IllegalArgumentException.class, () -> new Board(2, 6, List.of(a, duplicate), noExits));
        assertThrows(IllegalArgumentException.class,
                () -> new Board(2, 6, List.of(a), Map.of('A', Direction.UP)));
    }

    @Test
    void implementsValueSemantics() {
        Board first = fixture();
        Board second = fixture();
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, first.apply(new Move('A', Direction.RIGHT, 1), 'A'));
        assertNotEquals(first, "not a board");
        assertTrue(first.toString().contains("rows=3"));
        assertEquals(3, first.rows());
        assertEquals(6, first.cols());
        assertEquals(3, first.vehicles().size());
        assertEquals(Direction.RIGHT, first.exits().get('A'));
        assertTrue(first.isFree(new Position(1, 0)));
        assertFalse(first.isFree(new Position(0, 0)));
        assertFalse(first.isFree(new Position(-1, 0)));
    }
}
