
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates legal moves for a side on the board.
 * Also checks attacks, king safety, and game status.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Returns moves that do not leave the given color's
     * king in check. The board is restored after each move.
     */
    public static List<Move> legalMoves(Board board, Color color) {
        return legalMoves(board, color, "");
    }

    public static List<Move> legalMoves(
            Board board, Color color, String castlingRights) {
        return legalMoves(board, color, castlingRights, null);
    }

    public static List<Move> legalMoves(
            Board board, Color color, String castlingRights,
            Position enPassantTarget) {
        List<Move> legal = new ArrayList<>();
        List<Move> candidates = pseudoLegalMoves(board, color);

        addCastlingMoves(board, color, castlingRights, candidates);
        addEnPassantMoves(board, color, enPassantTarget, candidates);

        for (Move move : candidates) {
            board.apply(move);

            boolean inCheck;
            try {
                inCheck = isInCheck(board, color);
            } finally {
                board.undo(move);
            }

            if (!inCheck) {
                legal.add(move);
            }
        }

        return legal;
    }

    /**
     * Returns true if any piece of the attacking color
     * attacks the target square.
     *
     * @param board the current board
     * @param target the square being checked
     * @param attacker the attacking color
     * @return true if the target is attacked
     */
    public static boolean isAttacked(
            Board board, Position target, Color attacker) {

        for (Position from : board.positionsOf(attacker)) {
            Piece piece = board.pieceAt(from);

            if (piece.attacks(board, from, target)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns true if the given color's king is attacked
     * by the opposite color. A missing king is not in check.
     *
     * @param board the current board
     * @param color the king's color
     * @return true if the king is in check
     */
    public static boolean isInCheck(Board board, Color color) {
        Position king = board.kingPosition(color);

        if (king == null) {
            return false;
        }

        return isAttacked(board, king, color.opposite());
    }

    /**
     * Determines the current game status for the side
     * whose turn it is.
     *
     * @param board the current chess board
     * @param sideToMove the player whose turn it is
     * @return the current game status
     */
    public static GameStatus status(
            Board board, Color sideToMove) {

        boolean inCheck = isInCheck(board, sideToMove);
        boolean hasLegalMoves =
                !legalMoves(board, sideToMove).isEmpty();

        if (hasLegalMoves) {
            return inCheck
                    ? GameStatus.CHECK
                    : GameStatus.IN_PROGRESS;
        }

        return inCheck
                ? GameStatus.CHECKMATE
                : GameStatus.STALEMATE;
    }

    /**
     * Collects pseudo-legal moves for all pieces
     * of the given color.
     */
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        List<Move> moves = new ArrayList<>();

        for (Position from : board.positionsOf(color)) {
            moves.addAll(
                    board.pieceAt(from).pseudoLegalMoves(board, from)
            );
        }

        return moves;
    }

    private static void addCastlingMoves(
            Board board, Color color, String rights,
            List<Move> moves) {

        int rank = color == Color.WHITE ? 0 : 7;
        Position from = new Position(4, rank);
        Piece king = board.pieceAt(from);

        if (king == null || king.type() != PieceType.KING
                || king.color() != color
                || isInCheck(board, color)) {
            return;
        }

        for (boolean kingSide : new boolean[]{true, false}) {
            String right = color == Color.WHITE
                    ? (kingSide ? "K" : "Q")
                    : (kingSide ? "k" : "q");

            if (!rights.contains(right)) {
                continue;
            }

            int rookFile = kingSide ? 7 : 0;
            Piece rook = board.pieceAt(new Position(rookFile, rank));

            if (rook == null || rook.type() != PieceType.ROOK
                    || rook.color() != color) {
                continue;
            }

            boolean clear = true;

            for (int file = Math.min(4, rookFile) + 1;
                    file < Math.max(4, rookFile); file++) {
                if (!board.isEmpty(new Position(file, rank))) {
                    clear = false;
                    break;
                }
            }

            if (!clear) {
                continue;
            }

            Position middle = new Position(kingSide ? 5 : 3, rank);
            Position to = new Position(kingSide ? 6 : 2, rank);

            board.place(from, null);
            board.place(middle, king);

            boolean unsafe;

            try {
                unsafe = isAttacked(board, middle, color.opposite());
            } finally {
                board.place(middle, null);
                board.place(from, king);
            }

            if (!unsafe) {
                moves.add(new Move(from, to, king, null, null));
            }
        }
    }


    private static void addEnPassantMoves(
            Board board, Color color, Position target,
            List<Move> moves) {

        if (target == null || !board.isEmpty(target)) {
            return;
        }

        int direction = color == Color.WHITE ? 1 : -1;
        int requiredRank = color == Color.WHITE ? 5 : 2;

        if (target.rank() != requiredRank) {
            return;
        }

        int pawnRank = target.rank() - direction;

        Position capturedSquare =
                new Position(target.file(), pawnRank);

        Piece captured = board.pieceAt(capturedSquare);

        if (captured == null
                || captured.type() != PieceType.PAWN
                || captured.color() != color.opposite()) {
            return;
        }

        for (int offset : new int[]{-1, 1}) {
            int file = target.file() + offset;

            if (file < 0 || file > 7) {
                continue;
            }

            Position from = new Position(file, pawnRank);
            Piece pawn = board.pieceAt(from);

            if (pawn != null
                    && pawn.type() == PieceType.PAWN
                    && pawn.color() == color) {
                moves.add(Move.enPassant(
                        from, target, pawn, captured));
            }
        }
    }

}
