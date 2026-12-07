package hu.rushhour.service;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Move;
import hu.rushhour.domain.Vehicle;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Picks a random vehicle that can move, then a random legal move of that vehicle.
 */
public final class RandomMoveStrategy implements MoveStrategy {

    private final Random random;

    /**
     * Creates the strategy.
     *
     * @param random source of randomness (seed it for reproducible games)
     */
    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Optional<Move> chooseMove(Board board, char actorHero) {
        List<Character> movable = board.vehicles().stream()
                .map(Vehicle::id)
                .filter(id -> !board.legalMoves(id, actorHero).isEmpty())
                .toList();
        if (movable.isEmpty()) {
            return Optional.empty();
        }
        char chosen = movable.get(random.nextInt(movable.size()));
        List<Move> moves = board.legalMoves(chosen, actorHero);
        return Optional.of(moves.get(random.nextInt(moves.size())));
    }
}
