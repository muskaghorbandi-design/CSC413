package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpecialMovesTest {

    @Test
    void perftRestoresGameState() {
        Game game = Fen.load(
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/Pp2P3/2N2Q1p/1PPBBPPP/R3K2R b KQkq a3 0 1");

        var board = game.board().toString();
        var side = game.sideToMove();
        var history = game.history();
        var rights = game.castlingRights();
        var target = game.enPassantTarget();

        assertEquals(2149L, Perft.count(game, 2));

        assertEquals(board, game.board().toString());
        assertEquals(side, game.sideToMove());
        assertEquals(history, game.history());
        assertEquals(rights, game.castlingRights());
        assertEquals(target, game.enPassantTarget());
    }

    @Test
    void castlingUndoRestoresState() {
        Game game = Fen.load(
            "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");

        String before = game.board().toString();

        Move move = game.legalMoves().stream()
            .filter(m -> m.toString().equals("e1g1"))
            .findFirst().orElseThrow();

        game.play(move);

        assertEquals(PieceType.KING,
            game.board().pieceAt(Position.parse("g1")).type());

        assertEquals(PieceType.ROOK,
            game.board().pieceAt(Position.parse("f1")).type());

        assertEquals("kq", game.castlingRights());

        game.undoLastMove();

        assertEquals(before, game.board().toString());
        assertEquals("KQkq", game.castlingRights());
        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }

    @Test
    void enPassantUndoRestoresState() {
        Game game = Fen.load(
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/Pp2P3/2N2Q1p/1PPBBPPP/R3K2R b KQkq a3 0 1");

        String before = game.board().toString();

        Move move = game.legalMoves().stream()
            .filter(m -> m.toString().equals("b4a3"))
            .findFirst().orElseThrow();

        game.play(move);

        assertTrue(game.board().isEmpty(Position.parse("a4")));
        assertFalse(game.board().isEmpty(Position.parse("a3")));
        assertNull(game.enPassantTarget());

        game.undoLastMove();

        assertEquals(before, game.board().toString());
        assertEquals(Position.parse("a3"), game.enPassantTarget());
        assertEquals(Color.BLACK, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }
}
