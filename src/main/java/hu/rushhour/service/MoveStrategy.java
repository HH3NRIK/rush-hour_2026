package hu.rushhour.service;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Move;
import java.util.Optional;

/** Chooses the next move of a computer controlled player. */
public interface MoveStrategy {

    /**
     * Chooses a legal move.
     *
     * @param board     current board
     * @param actorHero hero car id of the computer player
     * @return the move, or empty if there is none
     */
    Optional<Move> chooseMove(Board board, char actorHero);
}
