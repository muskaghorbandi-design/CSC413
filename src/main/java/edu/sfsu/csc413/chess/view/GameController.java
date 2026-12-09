
package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.ComputerMoveValidator;
import edu.sfsu.csc413.chess.engine.ComputerOpponent;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.engine.RandomOpponent;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import javax.swing.Timer;
import java.util.List;
import java.util.Optional;

/**
 * Connects player actions to the chess game.
 * The model handles rules, and the view handles display.
 */
public class GameController {

    private final Game game;
    private final BoardView view;
    private final ComputerOpponent opponent = new RandomOpponent();
    private final ComputerMoveValidator validator = new ComputerMoveValidator();
    private boolean stopped;
    private boolean computerThinking;
    private Timer computerTimer;

    public GameController(Game game, BoardView view) {
        this.game = game;
        this.view = view;
    }

    /** Returns the game used by this controller. */
    public Game game() {
        return game;
    }

    /** Welcomes the player, draws the board, and starts the selected view. */
    public void start() {
        view.showMessage("Welcome to Chess!");
        view.render(game);
        view.start(this);
    }

    /** Handles actions until the game ends or the player chooses to stop. */
    public void runLoop() {
        while (!stopped && !game.isGameOver()) {
            PlayerAction action = view.nextAction(game);
            handle(action);
        }
    }

    private boolean computerMode() {
        return view instanceof SwingView swingView
                && swingView.isComputerMode();
    }

    private boolean computerTurn() {
        return computerMode()
                && game.sideToMove() == Color.BLACK;
    }

    private void cancelComputerMove() {
        if (computerTimer != null) {
            computerTimer.stop();
            computerTimer = null;
        }
        computerThinking = false;
    }

    private void scheduleComputerMove() {
        if (stopped || game.isGameOver() || !computerTurn()
                || computerThinking) {
            return;
        }

        SwingView swingView = (SwingView) view;

        if (!"Easy".equals(swingView.getDifficulty())) {
            view.showMessage("This difficulty is not connected yet.");
            return;
        }

        computerThinking = true;
        view.showMessage("Computer is thinking...");

        computerTimer = new Timer(300, event -> {
            computerThinking = false;
            computerTimer = null;

            if (stopped || game.isGameOver() || !computerTurn()) {
                return;
            }

            if (!"Easy".equals(swingView.getDifficulty())) {
                return;
            }

            Optional<Move> computerMove = opponent.chooseMove(game);

            if (computerMove.isPresent()
                    && validator.isValid(game, computerMove.get())) {
                Move move = computerMove.get();
                game.play(move);

                view.showMessage("Computer played " + move);
                view.render(game);
                finishGameIfOver();
            }
        });

        computerTimer.setRepeats(false);
        computerTimer.start();
    }

    private void finishGameIfOver() {
        if (!game.isGameOver()) {
            return;
        }

        GameStatus status = game.status();

        if (status == GameStatus.CHECKMATE) {
            view.showMessage(
                    "Checkmate. "
                            + game.sideToMove().opposite()
                            + " wins."
            );
        } else if (status == GameStatus.STALEMATE) {
            view.showMessage(
                    "Stalemate. The game is a draw."
            );
        }

        stopped = true;
        view.close();
    }

    /** Handles one action and updates the view. */
    public void handle(PlayerAction action) {

        if (stopped || game.isGameOver()) {
            return;
        }

        if (computerThinking && action instanceof PlayerAction.Move) {
            return;
        }

        if (computerTurn() && action instanceof PlayerAction.Move) {
            return;
        }

        switch (action) {
            case PlayerAction.Move moveAction -> {
                String notation = moveAction.notation();
                Optional<Move> move =
                        game.findLegalMove(notation);

                // Ask for a promotion piece if one was not given.
                if (move.isEmpty() && notation.length() == 4) {
                    PieceType choice = view.promotionChoice(game);

                    String promotionNotation = notation
                            + Character.toLowerCase(choice.symbol());

                    move = game.findLegalMove(promotionNotation);
                }

                if (move.isPresent()) {
                    game.play(move.get());
                } else {
                    view.showMessage(
                            "Not a legal move: '" + notation + "'."
                    );
                }
            }

            case PlayerAction.Undo ignored -> {
                // Stop any computer move that has not happened yet.
                boolean wasThinking = computerThinking;
                cancelComputerMove();

                if (game.undoLastMove().isEmpty()) {
                    view.showMessage("Nothing to undo.");
                } else if (computerMode()
                        && !wasThinking
                        && game.sideToMove() == Color.BLACK) {
                    // The computer's move was undone.
                    // Also undo the previous human move.
                    game.undoLastMove();
                }
            }

            case PlayerAction.ShowMoves ignored -> {
                List<String> moves = game.legalMoves()
                        .stream()
                        .map(Move::toString)
                        .sorted()
                        .toList();

                view.showMessage(
                        moves.size() + " legal moves: "
                                + String.join(" ", moves)
                );
            }

            case PlayerAction.Quit ignored -> {
                cancelComputerMove();
                stopped = true;
                view.showMessage("Goodbye.");
                view.close();
                return;
            }
        }

        view.render(game);
        finishGameIfOver();

        if (!stopped && action instanceof PlayerAction.Move) {
            scheduleComputerMove();
        }
    }
}
