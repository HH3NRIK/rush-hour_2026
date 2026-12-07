package hu.rushhour.persistence;

import java.util.List;

/** Stores the number of wins per player. */
public interface HighScoreRepository {

    /**
     * Increments the win counter of a player, creating the player on the first win.
     *
     * @param playerName the winner
     */
    void recordWin(String playerName);

    /**
     * Returns the best players, most wins first, ties ordered by name.
     *
     * @param limit maximum number of rows
     * @return the entries
     */
    List<HighScoreEntry> topScores(int limit);
}
