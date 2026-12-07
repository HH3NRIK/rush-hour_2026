package hu.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Move;
import org.junit.jupiter.api.Test;

class CommandParserTest {

    @Test
    void parsesMovesInSpacedAndCompactForm() {
        Command expected = new Command.MoveCommand(new Move('A', Direction.RIGHT, 3));
        assertEquals(expected, CommandParser.parse("A R 3"));
        assertEquals(expected, CommandParser.parse("  a r3 "));
        assertEquals(expected, CommandParser.parse("AR3"));
        assertEquals(new Command.MoveCommand(new Move('C', Direction.UP, 12)), CommandParser.parse("c u 12"));
    }

    @Test
    void parsesKeywords() {
        assertEquals(new Command.SaveCommand(), CommandParser.parse("save"));
        assertEquals(new Command.HelpCommand(), CommandParser.parse("HELP"));
        assertEquals(new Command.HelpCommand(), CommandParser.parse("?"));
        assertEquals(new Command.QuitCommand(), CommandParser.parse("quit"));
        assertEquals(new Command.QuitCommand(), CommandParser.parse("exit"));
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> CommandParser.parse(null));
        assertThrows(IllegalArgumentException.class, () -> CommandParser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("A X 1"));
        assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("A R"));
        assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("A R -1"));
        assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("A R 0"));
        assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("A R 99999999999999"));
    }
}
