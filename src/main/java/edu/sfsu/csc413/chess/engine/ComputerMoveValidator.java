package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

public class ComputerMoveValidator {

    public boolean isValid(Game game, Move move) {

        if (game.isGameOver()) {
            return false;
        }

        if (move == null) {
            return false;
        }

        return game.legalMoves().contains(move);
    }
}
