package hu.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.rushhour.domain.Board;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LayoutLoaderTest {

    private final LayoutLoader loader = new LayoutLoader();

    @Test
    void readsAValidFile(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("layout.txt");
        Files.write(file, List.of("EXIT A RIGHT", "EXIT B LEFT", "AA..", "..BB"));
        Board board = loader.loadOrDefault(file);
        assertEquals(2, board.rows());
        assertEquals(4, board.cols());
        assertEquals(board, loader.load(file));
    }

    @Test
    void fallsBackToTheDefaultWhenTheFileIsMissingOrInvalid(@TempDir Path dir) throws IOException {
        Board expected = loader.defaultBoard();
        assertEquals(expected, loader.loadOrDefault(dir.resolve("missing.txt")));
        assertEquals(expected, loader.loadOrDefault(null));
        Path broken = dir.resolve("broken.txt");
        Files.writeString(broken, "this is not a layout");
        assertEquals(expected, loader.loadOrDefault(broken));
    }

    @Test
    void loadReportsProblems(@TempDir Path dir) throws IOException {
        assertThrows(IOException.class, () -> loader.load(dir.resolve("missing.txt")));
        Path broken = dir.resolve("broken.txt");
        Files.writeString(broken, "xx");
        assertThrows(LayoutException.class, () -> loader.load(broken));
    }
}
