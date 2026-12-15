
package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.ComputerMoveValidator;
import edu.sfsu.csc413.chess.engine.ComputerOpponent;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.engine.GreedyOpponent;
import edu.sfsu.csc413.chess.engine.OpenAIOpponent;
import edu.sfsu.csc413.chess.engine.RandomOpponent;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.util.concurrent.ExecutionException;
import java.util.List;
import java.util.Optional;

/**
 * Connects player actions to the chess game.
 * The model handles rules, and the view handles display.
 */
public class GameController {

    private final Game game;
    private final BoardView view;
    private final ComputerOpponent easy = new RandomOpponent();
    private final ComputerOpponent medium = new GreedyOpponent();
    private final ComputerMoveValidator validator = new ComputerMoveValidator();
    private boolean stopped;
    private boolean computerThinking;
    private Timer computerTimer;
    private SwingWorker<String, Void> aiWorker;
    private final OpenAIOpponent chessmaster;

    public GameController(Game game, BoardView view) {
        this(game, view, new OpenAIOpponent());
    }

    GameController(Game game, BoardView view, OpenAIOpponent chessmaster) {
        this.chessmaster = chessmaster;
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

    boolean computerTurn() {
        return computerMode()
                && game.sideToMove() == Color.BLACK;
    }

    private void cancelComputerMove() {
        if (aiWorker != null) {
            aiWorker.cancel(true);
            aiWorker = null;
        }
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

        ComputerOpponent opponent = "Medium".equals(swingView.getDifficulty()) ? medium : easy;
        computerThinking = true;
        view.showMessage("Computer is thinking...");

        computerTimer = new Timer(300, event -> {
            if (event.getSource() != computerTimer) {
                return;
            }
            computerTimer = null;

            if (stopped || game.isGameOver() || !computerTurn()) {
                return;
            }

            if (swingView.isAiMode()) {
                requestAiMove();
            } else {
                playReply(opponent.chooseMove(game), "Computer");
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

    private void requestAiMove() {
        // Only send a snapshot to the worker. Swing owns the live game.
        String side = game.sideToMove().toString();
        String history = String.join(" ", game.history().stream().map(Move::toString).toList());
        List<String> moves = game.legalMoves().stream().map(Move::toString).toList();

        aiWorker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return chessmaster.chooseMoveNotation(side, history, moves);
            }

            @Override
            protected void done() {
                // Undo or Quit may have cancelled this request.
                if (isCancelled() || this != aiWorker) {
                    return;
                }
                aiWorker = null;
                if (stopped || game.isGameOver() || !computerTurn()) {
                    computerThinking = false;
                    return;
                }

                Optional<Move> reply = Optional.empty();
                try {
                    reply = game.findLegalMove(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    // The service may be offline or missing a key.
                }

                if (reply.isEmpty()) {
                    playReply(medium.chooseMove(game), "AI unavailable. Medium");
                } else {
                    playReply(reply, "AI");
                }
            }
        };
        aiWorker.execute();
    }

    private void playReply(Optional<Move> choice, String player) {
        computerThinking = false;
        if (choice.isEmpty() || !validator.isValid(game, choice.get())) {
            view.showMessage("Computer could not move. Use Undo to try again.");
            return;
        }
        Move move = choice.get();
        game.play(move);
        view.showMessage(player + " played " + move);
        view.render(game);
        finishGameIfOver();
    }
}
