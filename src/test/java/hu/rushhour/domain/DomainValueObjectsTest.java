package hu.rushhour.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DomainValueObjectsTest {

    @Test
    void positionIsImmutableAndComparableByValue() {
        Position p = new Position(1, 2);
        assertEquals(new Position(3, 1), p.moved(2, -1));
        assertEquals(new Position(1, 2), p);
        assertEquals(new Position(1, 2).hashCode(), p.hashCode());
        assertTrue(p.toString().contains("row=1"));
    }

    @Test
    void directionResolvesSymbolsCaseInsensitively() {
        assertEquals(Direction.UP, Direction.fromSymbol('u'));
        assertEquals(Direction.RIGHT, Direction.fromSymbol('R'));
        assertThrows(IllegalArgumentException.class, () -> Direction.fromSymbol('x'));
        assertEquals(Orientation.HORIZONTAL, Direction.LEFT.orientation());
        assertEquals(-1, Direction.LEFT.colDelta());
        assertEquals(1, Direction.DOWN.rowDelta());
        assertEquals('D', Direction.DOWN.symbol());
    }

    @Test
    void vehicleListsItsCellsAndLeadingCells() {
        Vehicle horizontal = new Vehicle('A', new Position(2, 3), 3, Orientation.HORIZONTAL);
        assertEquals(List.of(new Position(2, 3), new Position(2, 4), new Position(2, 5)), horizontal.cells());
        assertEquals(new Position(2, 5), horizontal.leadingCell(Direction.RIGHT));
        assertEquals(new Position(2, 3), horizontal.leadingCell(Direction.LEFT));

        Vehicle vertical = new Vehicle('C', new Position(0, 1), 2, Orientation.VERTICAL);
        assertEquals(List.of(new Position(0, 1), new Position(1, 1)), vertical.cells());
        assertEquals(new Position(1, 1), vertical.leadingCell(Direction.DOWN));
        assertEquals(new Position(0, 1), vertical.leadingCell(Direction.UP));
    }

    @Test
    void vehicleShiftReturnsNewInstanceAndRejectsWrongAxis() {
        Vehicle vehicle = new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL);
        Vehicle moved = vehicle.shifted(Direction.RIGHT, 3);
        assertEquals(new Position(0, 3), moved.origin());
        assertEquals(new Position(0, 0), vehicle.origin());
        assertThrows(IllegalArgumentException.class, () -> vehicle.shifted(Direction.UP, 1));
    }

    @Test
    void vehicleValidatesItsInvariants() {
        Position origin = new Position(0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('a', origin, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('A', origin, 1, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('A', origin, 4, Orientation.HORIZONTAL));
        assertThrows(NullPointerException.class, () -> new Vehicle('A', null, 2, Orientation.HORIZONTAL));
    }

    @Test
    void moveRequiresAtLeastOneStep() {
        assertThrows(IllegalArgumentException.class, () -> new Move('A', Direction.LEFT, 0));
        assertThrows(NullPointerException.class, () -> new Move('A', null, 1));
        assertEquals(new Move('A', Direction.LEFT, 2), new Move('A', Direction.LEFT, 2));
        assertNotEquals(new Move('A', Direction.LEFT, 2), new Move('A', Direction.LEFT, 3));
    }

    @Test
    void playerRequiresAName() {
        assertThrows(IllegalArgumentException.class, () -> new Player("  ", 'A', true));
        assertThrows(NullPointerException.class, () -> new Player(null, 'A', true));
        assertEquals("Eve", new Player("Eve", 'A', true).name());
    }
}
