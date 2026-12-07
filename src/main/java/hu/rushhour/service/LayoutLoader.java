package hu.rushhour.service;

import hu.rushhour.domain.Board;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads the starting layout from an external file and falls back to a built-in 6x12 board.
 */
public final class LayoutLoader {

    /** The built-in layout used when no valid external file is available. */
    public static final List<String> DEFAULT_LAYOUT = List.of(
            "EXIT A RIGHT",
            "EXIT B LEFT",
            "......E.....",
            "..C...E.....",
            "AAC.D.E.G...",
            "..C.D...GHBB",
            "...FFF..GH..",
            "......II....");

    private static final Logger LOG = LoggerFactory.getLogger(LayoutLoader.class);

    private final LayoutParser parser = new LayoutParser();

    /**
     * Returns the built-in board.
     *
     * @return the default board
     */
    public Board defaultBoard() {
        return parser.parse(DEFAULT_LAYOUT);
    }

    /**
     * Reads a board from a file.
     *
     * @param file the layout file
     * @return the board
     * @throws IOException     if the file cannot be read
     * @throws LayoutException if the content is invalid
     */
    public Board load(Path file) throws IOException {
        return parser.parse(Files.readAllLines(file, StandardCharsets.UTF_8));
    }

    /**
     * Reads a board from a file, using the built-in board when the file is missing or invalid.
     *
     * @param file the layout file, may be null
     * @return the board, never null
     */
    public Board loadOrDefault(Path file) {
        if (file == null || !Files.isRegularFile(file)) {
            LOG.info("No layout file at {}, using the default board", file);
            return defaultBoard();
        }
        try {
            Board board = load(file);
            LOG.info("Loaded layout from {}", file);
            return board;
        } catch (IOException | LayoutException e) {
            LOG.warn("Invalid layout file {} ({}), using the default board", file, e.getMessage());
            return defaultBoard();
        }
    }
}
