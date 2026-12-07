package hu.rushhour.ui;

import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Move;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns user input such as {@code "A R 3"}, {@code "c d1"} or {@code "save"} into a {@link Command}. */
public final class CommandParser {

    private static final Pattern MOVE = Pattern.compile("^([A-Za-z])\\s*([UDLRudlr])\\s*(\\d+)$");

    private CommandParser() {
    }

    /**
     * Parses a line of input.
     *
     * @param input the raw line, may be null
     * @return the command
     * @throws IllegalArgumentException with a user friendly message if the input is not understood
     */
    public static Command parse(String input) {
        String text = input == null ? "" : input.strip();
        switch (text.toLowerCase(Locale.ROOT)) {
            case "save":
                return new Command.SaveCommand();
            case "help", "?":
                return new Command.HelpCommand();
            case "quit", "exit":
                return new Command.QuitCommand();
            default:
                break;
        }
        Matcher matcher = MOVE.matcher(text);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Unrecognised input. Type a move like 'A R 2' or 'help'.");
        }
        int steps;
        try {
            steps = Integer.parseInt(matcher.group(3));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("That step count is far too large.", e);
        }
        if (steps < 1) {
            throw new IllegalArgumentException("A move must slide at least one cell.");
        }
        return new Command.MoveCommand(new Move(Character.toUpperCase(matcher.group(1).charAt(0)),
                Direction.fromSymbol(matcher.group(2).charAt(0)), steps));
    }
}
