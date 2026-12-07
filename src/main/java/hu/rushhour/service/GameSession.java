package hu.rushhour.service;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Move;
import hu.rushhour.domain.Player;
import java.util.List;
import java.util.Optional;

/**
 * Mutable state of one running match: the board, who is on turn and who has won.
 */
public final class GameSession {

    private static final int PLAYER_COUNT = 2;

    private Board board;
    private final List<Player> players;
    private int currentIndex;
    private Player winner;

    /**
     * Creates a session.
     *
     * @param board        the starting board
     * @param players      exactly two players with different hero cars
     * @param currentIndex index of the player on turn
     */
    public GameSession(Board board, List<Player> players, int currentIndex) {
        if (players.size() != PLAYER_COUNT) {
            throw new IllegalArgumentException("Exactly two players are required");
        }
        if (players.get(0).heroId() == players.get(1).heroId()) {
            throw new IllegalArgumentException("Players must have different hero cars");
        }
        if (currentIndex < 0 || currentIndex >= PLAYER_COUNT) {
            throw new IllegalArgumentException("Invalid player index: " + currentIndex);
        }
        this.board = board;
        this.players = List.copyOf(players);
        this.currentIndex = currentIndex;
    }

    public Board board() {
        return board;
    }

    public List<Player> players() {
        return players;
    }

    public int currentIndex() {
        return currentIndex;
    }

    public Player currentPlayer() {
        return players.get(currentIndex);
    }

    public Optional<Player> winner() {
        return Optional.ofNullable(winner);
    }

    public boolean isFinished() {
        return winner != null;
    }

    /**
     * Tells whether the player on turn may play the move.
     *
     * @param move the move
     * @return true if legal
     */
    public boolean isLegal(Move move) {
        return !isFinished() && board.isLegal(move, currentPlayer().heroId());
    }

    /**
     * Lists the legal moves of the player on turn.
     *
     * @return the moves, empty when the game is over or the player is stuck
     */
    public List<Move> legalMoves() {
        return isFinished() ? List.of() : board.legalMoves(currentPlayer().heroId());
    }

    /**
     * Plays a move for the player on turn, detects a win and passes the turn on.
     *
     * @param move the move
     * @throws IllegalArgumentException if the move is illegal (the state is left untouched)
     * @throws IllegalStateException    if the game is already finished
     */
    public void play(Move move) {
        ensureRunning();
        Player mover = currentPlayer();
        board = board.apply(move, mover.heroId());
        if (board.vehicle(mover.heroId()).isEmpty()) {
            winner = mover;
        } else {
            advanceTurn();
        }
    }

    /** Skips the turn of the player on turn, used when that player has no legal move. */
    public void pass() {
        ensureRunning();
        advanceTurn();
    }

    private void ensureRunning() {
        if (isFinished()) {
            throw new IllegalStateException("The game is already finished");
        }
    }

    private void advanceTurn() {
        currentIndex = (currentIndex + 1) % PLAYER_COUNT;
    }
}
