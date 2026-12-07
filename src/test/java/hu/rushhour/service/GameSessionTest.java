package hu.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Move;
import hu.rushhour.domain.Player;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameSessionTest {

    private static final Player HUMAN = new Player("Eve", Player.FIRST_HERO, true);
    private static final Player COMPUTER = new Player("Computer", Player.SECOND_HERO, false);

    private Board board;
    private GameSession session;

    @BeforeEach
    void setUp() {
        board = new LayoutParser().parse(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA....", "......", "....BB"));
        session = new GameSession(board, List.of(HUMAN, COMPUTER), 0);
    }

    @Test
    void humanStartsAndTurnsAlternate() {
        assertEquals(HUMAN, session.currentPlayer());
        session.play(new Move('A', Direction.RIGHT, 1));
        assertEquals(COMPUTER, session.currentPlayer());
        session.play(new Move('B', Direction.LEFT, 1));
        assertEquals(HUMAN, session.currentPlayer());
        assertFalse(session.isFinished());
    }

    @Test
    void illegalMoveLeavesTheStateUntouched() {
        assertThrows(IllegalArgumentException.class, () -> session.play(new Move('A', Direction.LEFT, 1)));
        assertEquals(HUMAN, session.currentPlayer());
        assertEquals(board, session.board());
    }

    @Test
    void leadingTheHeroCarOutWinsTheGame() {
        session.play(new Move('A', Direction.RIGHT, 6));
        assertTrue(session.isFinished());
        assertEquals(HUMAN, session.winner().orElseThrow());
        assertEquals(HUMAN, session.currentPlayer());
        assertThrows(IllegalStateException.class, () -> session.play(new Move('B', Direction.LEFT, 1)));
        assertThrows(IllegalStateException.class, () -> session.pass());
        assertTrue(session.legalMoves().isEmpty());
        assertFalse(session.isLegal(new Move('B', Direction.LEFT, 1)));
    }

    @Test
    void computerCanWinToo() {
        session.play(new Move('A', Direction.RIGHT, 1));
        session.play(new Move('B', Direction.LEFT, 6));
        assertEquals(COMPUTER, session.winner().orElseThrow());
    }

    @Test
    void opponentCannotPushTheHeroCarOut() {
        assertFalse(session.isLegal(new Move('B', Direction.LEFT, 5)));
        assertTrue(session.isLegal(new Move('B', Direction.LEFT, 1)));
    }

    @Test
    void passHandsOverTheTurn() {
        session.pass();
        assertEquals(COMPUTER, session.currentPlayer());
        assertEquals(1, session.currentIndex());
        assertEquals(2, session.players().size());
        assertTrue(session.winner().isEmpty());
        assertFalse(session.legalMoves().isEmpty());
    }

    @Test
    void validatesConstruction() {
        assertThrows(IllegalArgumentException.class, () -> new GameSession(board, List.of(HUMAN), 0));
        assertThrows(IllegalArgumentException.class,
                () -> new GameSession(board, List.of(HUMAN, new Player("Twin", 'A', false)), 0));
        assertThrows(IllegalArgumentException.class,
                () -> new GameSession(board, List.of(HUMAN, COMPUTER), 2));
    }
}
