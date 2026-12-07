package hu.rushhour.persistence;

/**
 * One row of the high score table.
 *
 * @param name player name
 * @param wins number of won games
 */
public record HighScoreEntry(String name, int wins) {
}
