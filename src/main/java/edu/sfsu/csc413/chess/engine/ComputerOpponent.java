package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import java.util.Optional;

public interface ComputerOpponent {

    Optional<Move> chooseMove(Game game);

}
