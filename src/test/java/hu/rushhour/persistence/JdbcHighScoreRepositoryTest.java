package hu.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcHighScoreRepositoryTest {

    private JdbcHighScoreRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JdbcHighScoreRepository("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
    }

    @Test
    void startsEmpty() {
        assertTrue(repository.topScores(10).isEmpty());
    }

    @Test
    void countsWinsPerPlayerAndOrdersTheTable() {
        repository.recordWin("Bob");
        repository.recordWin("Alice");
        repository.recordWin("Alice");
        repository.recordWin("Carol");
        assertEquals(List.of(new HighScoreEntry("Alice", 2), new HighScoreEntry("Bob", 1),
                new HighScoreEntry("Carol", 1)), repository.topScores(10));
    }

    @Test
    void honoursTheLimit() {
        repository.recordWin("Alice");
        repository.recordWin("Bob");
        assertEquals(1, repository.topScores(1).size());
    }

    @Test
    void rejectsInvalidNames() {
        assertThrows(IllegalArgumentException.class, () -> repository.recordWin("   "));
        assertThrows(IllegalArgumentException.class, () -> repository.recordWin("x".repeat(101)));
        assertThrows(NullPointerException.class, () -> repository.recordWin(null));
    }

    @Test
    void reportsUnavailableDatabases() {
        assertThrows(PersistenceException.class, () -> new JdbcHighScoreRepository("jdbc:unknown:nothing"));
    }
}
