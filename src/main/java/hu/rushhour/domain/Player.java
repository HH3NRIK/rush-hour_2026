package hu.rushhour.domain;

import java.util.Objects;

/**
 * A participant of the game and the hero car it has to lead out of the board.
 *
 * @param name   display name
 * @param heroId id of the hero car
 * @param human  true if a person controls the player, false if the computer does
 */
public record Player(String name, char heroId, boolean human) {

    public static final char FIRST_HERO = 'A';
    public static final char SECOND_HERO = 'B';

    /** Validates the invariants of the value object. */
    public Player {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Player name must not be blank");
        }
    }
}
