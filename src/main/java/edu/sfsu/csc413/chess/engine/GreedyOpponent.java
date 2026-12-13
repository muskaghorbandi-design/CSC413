package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.Optional;

/** Choose the largest immediate material gain, ignoring future replies. */
public class GreedyOpponent implements ComputerOpponent {
    @Override
    public Optional<Move> chooseMove(Game game) {
        if (game.isGameOver()) {
            return Optional.empty();
        }

        Move best = null;
        int bestScore = -1;
        for (Move move : game.legalMoves()) {
            int score = move.isCapture() ? value(move.captured().type()) : 0;
            if (move.isPromotion()) {
                // The new piece replaces the pawn we already own.
                score += value(move.promotesTo()) - value(PieceType.PAWN);
            }
            // Keep the first move when scores tie.
            if (score > bestScore) {
                best = move;
                bestScore = score;
            }
        }
        return Optional.ofNullable(best);
    }

    private int value(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            case KING -> 0; // Kings are never captured in a legal game.
        };
    }
}
