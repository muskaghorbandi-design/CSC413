package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import java.util.List;

public final class Perft {

    private Perft() {
    }

    public static long count(Game game, int depth) {
        if (depth < 0) {
            throw new IllegalArgumentException("Negative depth");
        }

        if (depth == 0) {
            return 1;
        }

        long total = 0;

        for (Move move : List.copyOf(game.legalMoves())) {
            game.play(move);

            try {
                total += count(game, depth - 1);
            } finally {
                game.undoLastMove();
            }
        }

        return total;
    }
}
