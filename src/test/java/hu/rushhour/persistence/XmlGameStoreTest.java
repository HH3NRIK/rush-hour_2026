package hu.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Move;
import hu.rushhour.domain.Player;
import hu.rushhour.service.GameSession;
import hu.rushhour.service.LayoutLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class XmlGameStoreTest {

    private static GameSession session() {
        GameSession session = new GameSession(new LayoutLoader().defaultBoard(),
                List.of(new Player("Eve", Player.FIRST_HERO, true), new Player("Computer", Player.SECOND_HERO, false)),
                0);
        session.play(new Move('E', Direction.DOWN, 1));
        return session;
    }

    @Test
    void roundTripPreservesTheWholeGame(@TempDir Path dir) throws IOException {
        XmlGameStore store = new XmlGameStore(dir.resolve("nested").resolve("save.xml"));
        GameSession original = session();
        store.save(original);

        GameSession restored = store.load().orElseThrow();
        assertEquals(original.board(), restored.board());
        assertEquals(original.players(), restored.players());
        assertEquals(original.currentIndex(), restored.currentIndex());
    }

    @Test
    void loadingWithoutASaveYieldsNothing(@TempDir Path dir) throws IOException {
        assertTrue(new XmlGameStore(dir.resolve("none.xml")).load().isEmpty());
    }

    @Test
    void rejectsMalformedAndIncompleteFiles(@TempDir Path dir) throws IOException {
        Path garbage = dir.resolve("garbage.xml");
        Files.writeString(garbage, "this is no xml");
        assertThrows(IOException.class, () -> new XmlGameStore(garbage).load());

        Path incomplete = dir.resolve("incomplete.xml");
        Files.writeString(incomplete, "<game rows=\"3\" cols=\"3\" turn=\"0\"/>");
        assertThrows(IOException.class, () -> new XmlGameStore(incomplete).load());
    }

    @Test
    void refusesDoctypeDeclarations(@TempDir Path dir) throws IOException {
        Path evil = dir.resolve("evil.xml");
        Files.writeString(evil, "<!DOCTYPE game [<!ENTITY x \"y\">]><game rows=\"1\" cols=\"1\" turn=\"0\"/>");
        assertThrows(IOException.class, () -> new XmlGameStore(evil).load());
    }
}
