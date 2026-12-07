package hu.rushhour.persistence;

import hu.rushhour.service.GameSession;
import java.io.IOException;
import java.util.Optional;

/** Saves and restores a running game. */
public interface GameStore {

    /**
     * Writes the session to the store.
     *
     * @param session the running game
     * @throws IOException if writing fails
     */
    void save(GameSession session) throws IOException;

    /**
     * Restores the saved session.
     *
     * @return the session, or empty if nothing has been saved
     * @throws IOException if the save is unreadable or invalid
     */
    Optional<GameSession> load() throws IOException;
}
