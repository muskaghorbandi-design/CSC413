package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class RandomOpponent implements ComputerOpponent {

    private final Random random = new Random();

    @Override
    public Optional<Move> chooseMove(Game game) {

        List<Move> moves = game.legalMoves();

        if (moves.isEmpty()) {
            return Optional.empty();
        }

        int index = random.nextInt(moves.size());

        return Optional.of(moves.get(index));
    }
}
