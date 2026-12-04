
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is,
 * and the moves played so far.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    private Color sideToMove;

    private String castlingRights = "";
    private Position enPassantTarget;
    private final List<Position> enPassantHistory = new ArrayList<>();

    public Position enPassantTarget() {
        return enPassantTarget;
    }

    void setEnPassantTarget(Position target) {
        this.enPassantTarget = target;
    }

    private final List<String> castlingHistory = new ArrayList<>();

    public String castlingRights() {
        return castlingRights;
    }

    void setCastlingRights(String rights) {
        this.castlingRights = rights.equals("-") ? "" : rights;
    }

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE);
        this.castlingRights = "KQkq";
    }

    /**
     * Starts a game from a given board and side to move.
     */
    public Game(Board board, Color sideToMove) {
        this.board = board;
        this.sideToMove = sideToMove;
    }

    /**
     * Returns the board for this game.
     */
    public Board board() {
        return board;
    }

    /**
     * Returns the side whose turn it is.
     */
    public Color sideToMove() {
        return sideToMove;
    }

    /**
     * Returns a copy of the moves played so far.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Returns all legal moves for the side to move.
     */
    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(
                board, sideToMove, castlingRights, enPassantTarget);
    }

    /**
     * Finds a legal move matching the given notation.
     *
     * Examples: e2e4 or e7e8q.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }

        return Optional.empty();
    }

    /**
     * Plays a legal move and passes the turn.
     */
    public void play(Move move) {

        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException(
                    "Illegal move: " + move
            );
        }

        castlingHistory.add(castlingRights);
        enPassantHistory.add(enPassantTarget);

        enPassantTarget = null;

        if (move.moved().type() == PieceType.PAWN
                && Math.abs(move.to().rank()
                - move.from().rank()) == 2) {
            enPassantTarget = new Position(
                    move.from().file(),
                    (move.from().rank() + move.to().rank()) / 2);
        }

        updateCastlingRights(move);
        board.apply(move);

        history.add(move);

        sideToMove = sideToMove.opposite();
    }

    /**
     * Undoes the most recently played move.
     */
    public Optional<Move> undoLastMove() {

        if (history.isEmpty()) {
            return Optional.empty();
        }

        Move move = history.remove(history.size() - 1);

        board.undo(move);
        enPassantTarget = enPassantHistory.remove(
                enPassantHistory.size() - 1);

        castlingRights = castlingHistory.remove(
                castlingHistory.size() - 1);

        sideToMove = sideToMove.opposite();

        return Optional.of(move);
    }

    private void updateCastlingRights(Move move) {
        Color color = move.moved().color();

        if (move.moved().type() == PieceType.KING) {
            if (color == Color.WHITE) {
                removeRight("K");
                removeRight("Q");
            } else {
                removeRight("k");
                removeRight("q");
            }
        }

        if (move.moved().type() == PieceType.ROOK) {
            removeRookRight(move.from(), color);
        }

        if (move.captured() != null
                && move.captured().type() == PieceType.ROOK) {
            removeRookRight(move.to(), move.captured().color());
        }
    }

    private void removeRookRight(Position square, Color color) {
        int rank = color == Color.WHITE ? 0 : 7;

        if (square.rank() != rank) {
            return;
        }

        if (square.file() == 0) {
            removeRight(color == Color.WHITE ? "Q" : "q");
        } else if (square.file() == 7) {
            removeRight(color == Color.WHITE ? "K" : "k");
        }
    }

    private void removeRight(String right) {
        castlingRights = castlingRights.replace(right, "");
    }

    // M6: Game status

    /**
     * Returns the current game status.
     *
     * The MoveGenerator determines whether the game
     * is in progress, check, checkmate, or stalemate.
     */
    public GameStatus status() {
        boolean inCheck = MoveGenerator.isInCheck(board, sideToMove);

        if (!legalMoves().isEmpty()) {
            return inCheck
                    ? GameStatus.CHECK
                    : GameStatus.IN_PROGRESS;
        }

        return inCheck
                ? GameStatus.CHECKMATE
                : GameStatus.STALEMATE;
    }

    /**
     * Returns true if the game has ended
     * in checkmate or stalemate.
     */
    public boolean isGameOver() {
        return status().isGameOver();
    }
}
