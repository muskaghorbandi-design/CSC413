package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Color;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class ComputerOpponentTest {

    private final ComputerMoveValidator validator =
            new ComputerMoveValidator();

    @Test
    public void testLegalMove() {

        Game game = new Game();

        Move move = game.findLegalMove("e2e4").orElseThrow();

        assertTrue(validator.isValid(game, move));
    }

    @Test
    public void testIllegalMove() {

        Game game = new Game();

        Move move = game.findLegalMove("e2e4").orElseThrow();

        game.play(move);

        assertFalse(validator.isValid(game, move));
    }

    @Test
    public void testNullMove() {

        Game game = new Game();

        assertFalse(validator.isValid(game, null));
    }

    @Test
    public void testTurnSwitching() {

        Game game = new Game();

        assertEquals(Color.WHITE, game.sideToMove());

        Move move = game.legalMoves().get(0);

        game.play(move);

        assertEquals(Color.BLACK, game.sideToMove());
    }

    @Test
    public void testCheckmate() {

        Game game = Fen.load(
                "7k/6Q1/6K1/8/8/8/8/8 b - - 0 1"
        );

        assertTrue(game.isGameOver());

        assertEquals(GameStatus.CHECKMATE, game.status());

        assertFalse(validator.isValid(game, null));
    }

    @Test
    public void testStalemate() {

        Game game = Fen.load(
                "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1"
        );

        assertTrue(game.isGameOver());

        assertEquals(GameStatus.STALEMATE, game.status());

        assertFalse(validator.isValid(game, null));
    }

    @Test
    public void testSimulate100Games() {

        Random random = new Random(42);

        for (int i = 0; i < 100; i++) {

            Game game = new Game();

            for (int turn = 0; turn < 200; turn++) {

                if (game.isGameOver()) {
                    break;
                }

                List<Move> moves = game.legalMoves();

                assertFalse(moves.isEmpty());

                Move move = moves.get(
                        random.nextInt(moves.size())
                );

                assertTrue(validator.isValid(game, move));

                Color previous = game.sideToMove();

                game.play(move);

                assertEquals(
                        previous.opposite(),
                        game.sideToMove()
                );
            }
        }
    }
}
