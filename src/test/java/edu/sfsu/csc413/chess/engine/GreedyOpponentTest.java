package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GreedyOpponentTest {
    private final GreedyOpponent greedy = new GreedyOpponent();

    @Test
    void prefersQueenCaptureOverPawn() {
        Game game = Fen.load("7k/8/8/3p4/3R2q1/8/8/K7 w - - 0 1");
        assertTrue(game.findLegalMove("d4d5").isPresent());
        assertEquals("d4g4", greedy.chooseMove(game).orElseThrow().toString());
    }

    @Test
    void prefersQueenPromotionAndAddsCaptureGain() {
        Game game = Fen.load("1r5k/P7/8/8/8/8/8/7K w - - 0 1");
        assertTrue(game.findLegalMove("a7a8q").isPresent());
        Move move = greedy.chooseMove(game).orElseThrow();
        assertEquals(PieceType.QUEEN, move.promotesTo());
        assertEquals("a7b8q", move.toString());
    }

    @Test
    void takesFirstLegalMoveWhenAllScoresTie() {
        Game game = new Game();
        assertEquals(game.legalMoves().getFirst(), greedy.chooseMove(game).orElseThrow());
    }

    @Test
    void noMoveAfterCheckmate() {
        Game game = Fen.load("7k/6Q1/6K1/8/8/8/8/8 b - - 0 1");
        assertEquals(GameStatus.CHECKMATE, game.status());
        assertTrue(greedy.chooseMove(game).isEmpty());
    }

    @Test
    void noMoveAfterStalemate() {
        Game game = Fen.load("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1");
        assertEquals(GameStatus.STALEMATE, game.status());
        assertTrue(greedy.chooseMove(game).isEmpty());
    }

    @Test
    void choosingDoesNotChangeGame() {
        Game game = new Game();
        game.play(game.findLegalMove("e2e4").orElseThrow());
        String board = game.board().toString();
        Color turn = game.sideToMove();
        var history = game.history();
        var target = game.enPassantTarget();
        String rights = game.castlingRights();

        assertTrue(greedy.chooseMove(game).isPresent());

        assertEquals(board, game.board().toString());
        assertEquals(turn, game.sideToMove());
        assertEquals(history, game.history());
        assertEquals(target, game.enPassantTarget());
        assertEquals(rights, game.castlingRights());
    }

    @Test
    void randomAndGreedyPlayValidatedTurns() {
        Game game = new Game();
        ComputerOpponent random = new RandomOpponent();
        ComputerMoveValidator validator = new ComputerMoveValidator();
        // Bound the simulation because the game may repeat positions.
        for (int i = 0; i < 100 && !game.isGameOver(); i++) {
            Color turn = game.sideToMove();
            ComputerOpponent player = turn == Color.WHITE ? random : greedy;
            Move move = player.chooseMove(game).orElseThrow();
            assertTrue(validator.isValid(game, move));
            game.play(move);
            assertEquals(turn.opposite(), game.sideToMove());
        }
        assertTrue(game.history().size() >= 2);
    }
}
