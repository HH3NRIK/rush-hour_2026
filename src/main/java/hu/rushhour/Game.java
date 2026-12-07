package hu.rushhour;

import hu.rushhour.persistence.HighScoreRepository;
import hu.rushhour.persistence.JdbcHighScoreRepository;
import hu.rushhour.persistence.PersistenceException;
import hu.rushhour.persistence.XmlGameStore;
import hu.rushhour.service.LayoutLoader;
import hu.rushhour.service.RandomMoveStrategy;
import hu.rushhour.ui.ConsoleView;
import hu.rushhour.ui.GameController;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application bootstrap: wires the collaborators together and starts the command line game.
 */
public final class Game {

    private static final Logger LOG = LoggerFactory.getLogger(Game.class);
    private static final String DEFAULT_LAYOUT_FILE = "layout.txt";
    private static final String SAVE_FILE = "savegame.xml";
    private static final String DEFAULT_DB_URL = "jdbc:h2:file:./data/rushhour";
    private static final String FALLBACK_DB_URL = "jdbc:h2:mem:rushhour;DB_CLOSE_DELAY=-1";

    private Game() {
    }

    /**
     * Starts the game.
     *
     * @param args optional first argument: path of the layout file (default {@code layout.txt});
     *             the database can be changed with {@code -Drushhour.db=<jdbc url>}
     */
    public static void start(String[] args) {
        Path layoutFile = Path.of(args.length > 0 ? args[0] : DEFAULT_LAYOUT_FILE);
        LayoutLoader layoutLoader = new LayoutLoader();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new GameController(
                in,
                new ConsoleView(System.out),
                () -> layoutLoader.loadOrDefault(layoutFile),
                new RandomMoveStrategy(new Random()),
                createRepository(System.getProperty("rushhour.db", DEFAULT_DB_URL)),
                new XmlGameStore(Path.of(SAVE_FILE))).run();
    }

    private static HighScoreRepository createRepository(String url) {
        try {
            return new JdbcHighScoreRepository(url);
        } catch (PersistenceException e) {
            LOG.error("Database {} is not available, scores will only be kept in memory", url, e);
            return new JdbcHighScoreRepository(FALLBACK_DB_URL);
        }
    }
}
