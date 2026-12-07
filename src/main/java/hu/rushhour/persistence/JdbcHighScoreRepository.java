package hu.rushhour.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Plain JDBC implementation, one short-lived connection per operation. */
public final class JdbcHighScoreRepository implements HighScoreRepository {

    private static final int MAX_NAME_LENGTH = 100;

    private final String url;

    /**
     * Connects to the database and creates the table if needed.
     *
     * @param jdbcUrl JDBC url, e.g. {@code jdbc:h2:file:./data/rushhour}
     */
    public JdbcHighScoreRepository(String jdbcUrl) {
        this.url = Objects.requireNonNull(jdbcUrl, "jdbcUrl");
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS high_score ("
                    + "player_name VARCHAR(" + MAX_NAME_LENGTH + ") PRIMARY KEY, "
                    + "wins INT NOT NULL)");
        } catch (SQLException e) {
            throw new PersistenceException("Cannot initialise the high score table", e);
        }
    }

    private Connection open() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public void recordWin(String playerName) {
        String name = Objects.requireNonNull(playerName, "playerName").strip();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Player name must be 1-" + MAX_NAME_LENGTH + " characters");
        }
        try (Connection connection = open()) {
            connection.setAutoCommit(false);
            try {
                if (increment(connection, name) == 0) {
                    insert(connection, name);
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenceException("Cannot record the win of " + name, e);
        }
    }

    private int increment(Connection connection, String name) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE high_score SET wins = wins + 1 WHERE player_name = ?")) {
            statement.setString(1, name);
            return statement.executeUpdate();
        }
    }

    private void insert(Connection connection, String name) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO high_score (player_name, wins) VALUES (?, 1)")) {
            statement.setString(1, name);
            statement.executeUpdate();
        }
    }

    @Override
    public List<HighScoreEntry> topScores(int limit) {
        List<HighScoreEntry> result = new ArrayList<>();
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT player_name, wins FROM high_score ORDER BY wins DESC, player_name ASC LIMIT ?")) {
            statement.setInt(1, limit);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    result.add(new HighScoreEntry(rows.getString("player_name"), rows.getInt("wins")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenceException("Cannot read the high scores", e);
        }
        return result;
    }
}
