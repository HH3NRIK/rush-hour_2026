package hu.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Move;
import hu.rushhour.persistence.GameStore;
import hu.rushhour.persistence.HighScoreEntry;
import hu.rushhour.persistence.HighScoreRepository;
import hu.rushhour.persistence.PersistenceException;
import hu.rushhour.service.GameSession;
import hu.rushhour.service.LayoutParser;
import hu.rushhour.service.MoveStrategy;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameControllerTest {

    private HighScoreRepository scores;
    private GameStore store;
    private MoveStrategy computer;
    private ByteArrayOutputStream bytes;

    @BeforeEach
    void setUp() {
        scores = mock(HighScoreRepository.class);
        store = mock(GameStore.class);
        computer = mock(MoveStrategy.class);
        bytes = new ByteArrayOutputStream();
    }

    private String run(String input) {
        Board board = new LayoutParser().parse(List.of(
                "EXIT A RIGHT", "EXIT B LEFT", "AA....", "......", "....BB"));
        new GameController(new BufferedReader(new StringReader(input)), new ConsoleView(new PrintStream(bytes, true)),
                () -> board, computer, scores, store).run();
        return bytes.toString();
    }

    @Test
    void humanWinsAgainstTheComputerAndTheResultIsStored() {
        String output = run("1\n2\nTester\nA R 6\n4\n");
        assertTrue(output.contains("Tester wins"));
        verify(scores).recordWin("Tester");
    }

    @Test
    void computerWinsAndTheResultIsStored() {
        when(computer.chooseMove(any(Board.class), eq('B'))).thenReturn(Optional.of(new Move('B', Direction.LEFT, 6)));
        String output = run("1\n2\nTester\nA R 1\n4\n");
        assertTrue(output.contains("Computer moves: B L 6"));
        assertTrue(output.contains("Computer wins"));
        verify(scores).recordWin("Computer");
    }

    @Test
    void twoPlayersTakeTurnsAndTheSecondPlayerCanWin() {
        String output = run("1\n1\nTester\nOther\nA R 1\nB L 6\n4\n");
        assertTrue(output.contains("Other wins"));
        verify(scores).recordWin("Other");
        org.mockito.Mockito.verifyNoInteractions(computer);
    }

    @Test
    void twoPlayersFirstPlayerCanWin() {
        String output = run("1\n1\nTester\nOther\nA R 6\n4\n");
        assertTrue(output.contains("Tester wins"));
        verify(scores).recordWin("Tester");
    }

    @Test
    void asksAgainForAnInvalidGameMode() {
        assertTrue(run("1\n9\n").contains("Please choose 1 or 2."));
    }

    @Test
    void quittingAbandonsTheGameWithoutAScore() {
        String output = run("1\n2\nTester\nquit\n4\n");
        assertTrue(output.contains("Game abandoned"));
        verify(scores, never()).recordWin(anyString());
    }

    @Test
    void invalidAndIllegalInputIsRejectedWithAMessage() {
        String output = run("1\n2\nTester\nxx\nA L 1\nhelp\nquit\n4\n");
        assertTrue(output.contains("Unrecognised input"));
        assertTrue(output.contains("Illegal move"));
        assertTrue(output.contains("Other commands"));
    }

    @Test
    void savesTheRunningGame() throws IOException {
        String output = run("1\n2\nTester\nsave\nquit\n4\n");
        verify(store).save(any(GameSession.class));
        assertTrue(output.contains("Game saved"));
    }

    @Test
    void reportsFailingSaves() throws IOException {
        org.mockito.Mockito.doThrow(new IOException("disk full")).when(store).save(any(GameSession.class));
        assertTrue(run("1\n2\nTester\nsave\nquit\n4\n").contains("Could not save the game"));
    }

    @Test
    void continuesASavedGame() throws IOException {
        Board board = new LayoutParser().parse(List.of("EXIT A RIGHT", "EXIT B LEFT", "AA..", "..BB"));
        GameSession saved = new GameSession(board, List.of(
                new hu.rushhour.domain.Player("Eve", 'A', true),
                new hu.rushhour.domain.Player("Computer", 'B', false)), 0);
        when(store.load()).thenReturn(Optional.of(saved));
        String output = run("2\nA R 4\n4\n");
        assertTrue(output.contains("Eve wins"));
        verify(scores).recordWin("Eve");
    }

    @Test
    void reportsMissingAndBrokenSaves() throws IOException {
        assertTrue(run("2\n4\n").contains("No saved game found"));
        when(store.load()).thenThrow(new IOException("corrupt"));
        assertTrue(run("2\n4\n").contains("Could not load the saved game"));
    }

    @Test
    void showsTheHighScoreTable() {
        when(scores.topScores(anyInt())).thenReturn(List.of(new HighScoreEntry("Zed", 2)));
        assertTrue(run("3\n9\n4\n").contains("Zed"));
    }

    @Test
    void survivesAFailingDatabase() {
        org.mockito.Mockito.doThrow(new PersistenceException("down", null)).when(scores).recordWin(anyString());
        when(scores.topScores(anyInt())).thenThrow(new PersistenceException("down", null));
        String output = run("1\n2\nTester\nA R 6\n4\n");
        assertTrue(output.contains("could not be saved"));
        assertTrue(output.contains("not available"));
    }

    @Test
    void endsGracefullyWhenTheInputEnds() {
        assertTrue(run("").contains("RUSH HOUR"));
        assertTrue(run("1\n").contains("Game mode"));
        assertTrue(run("1\n2\n").contains("Enter your name"));
        assertTrue(run("1\n1\nTester\n").contains("Player two (B), enter your name"));
        assertTrue(run("1\n2\nTester\n").contains("Tester (A)"));
    }

    @Test
    void asksAgainForInvalidNames() {
        assertTrue(run("1\n2\n   \n" + "x".repeat(40) + "\nOk\nquit\n4\n").contains("The name must be"));
    }
}
