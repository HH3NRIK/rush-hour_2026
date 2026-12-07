package hu.rushhour.ui;

import hu.rushhour.domain.Move;

/** A parsed line typed by a human player. */
public sealed interface Command {

    /**
     * Slide a vehicle.
     *
     * @param move the requested move
     */
    record MoveCommand(Move move) implements Command {
    }

    /** Save the running game. */
    record SaveCommand() implements Command {
    }

    /** Show the help text. */
    record HelpCommand() implements Command {
    }

    /** Abandon the running game. */
    record QuitCommand() implements Command {
    }
}
