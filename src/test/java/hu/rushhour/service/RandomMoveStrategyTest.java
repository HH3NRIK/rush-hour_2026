package hu.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Move;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RandomMoveStrategyTest {

    @Test
    void alwaysReturnsALegalMove() {
        Board board = new LayoutLoader().defaultBoard();
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(7));
        for (int i = 0; i < 200; i++) {
            Move move = strategy.chooseMove(board, 'B').orElseThrow();
            assertTrue(board.isLegal(move, 'B'));
        }
    }

    @Test
    void variesTheChosenVehicle() {
        Board board = new LayoutLoader().defaultBoard();
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(3));
        Set<Character> vehicles = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            vehicles.add(strategy.chooseMove(board, 'B').orElseThrow().vehicleId());
        }
        assertTrue(vehicles.size() > 1);
    }

    @Test
    void returnsEmptyWhenNothingCanMove() {
        Board stuck = new LayoutParser().parse(List.of("EXIT A RIGHT", "EXIT B LEFT", "AABB"));
        Optional<Move> move = new RandomMoveStrategy(new Random(1)).chooseMove(stuck, 'B');
        assertEquals(Optional.empty(), move);
    }
}
