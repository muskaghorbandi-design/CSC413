
package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.ComputerMoveValidator;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.engine.OpenAIOpponent;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class GameController {

    private final Game game;
    private final BoardView view;

    private final OpenAIOpponent chessmasterOpponent =
            new OpenAIOpponent();

    private final ComputerMoveValidator validator =
            new ComputerMoveValidator();

    private boolean stopped;
    private boolean computerThinking;
    private Timer computerTimer;

    // Used to ignore outdated AI responses.
    private long requestVersion;

    public GameController(Game game, BoardView view) {
        this.game = game;
        this.view = view;
    }

    public Game game() {
        return game;
    }

    public void start() {
        view.showMessage("Welcome to Chess!");
        view.render(game);
        view.start(this);
    }

    public void runLoop() {
        while (!stopped && !game.isGameOver()) {
            PlayerAction action = view.nextAction(game);
            handle(action);
        }
    }

    private boolean computerMode() {
        return view instanceof SwingView swingView
                && swingView.getGameModeIndex() != 0;
    }

    private boolean computerTurn() {
        return computerMode()
                && game.sideToMove() == Color.BLACK;
    }

    private String selectedOpponent() {

        if (!(view instanceof SwingView swingView)) {
            return "";
        }

        // Human vs AI always uses OpenAI.
        if (swingView.getGameModeIndex() == 1) {
            return "AI Chessmaster";
        }

        // Human vs Computer uses difficulty.
        if (swingView.getGameModeIndex() == 2) {
            return swingView.getDifficulty();
        }

        return "";
    }

    private void cancelComputerMove() {

        requestVersion++;

        if (computerTimer != null) {
            computerTimer.stop();
            computerTimer = null;
        }

        computerThinking = false;
    }

    /**
     * Called when the game mode or difficulty changes.
     */
    public void cancelPendingComputerMove() {

        cancelComputerMove();

        if (!stopped && computerTurn()) {
            scheduleComputerMove();
        }
    }

    private void scheduleComputerMove() {

        if (stopped
                || game.isGameOver()
                || !computerTurn()
                || computerThinking) {
            return;
        }

        String opponent = selectedOpponent();

        if (!"Easy".equals(opponent)
                && !"AI Chessmaster".equals(opponent)) {

            view.showMessage(
                    "This difficulty is not connected yet.");
            return;
        }

        computerThinking = true;
        long version = ++requestVersion;

        // Capture game information before the API call.
        String side = game.sideToMove().toString();

        String history = game.history()
                .stream()
                .map(Move::toString)
                .collect(Collectors.joining(" "));

        List<String> legalMoves = game.legalMoves()
                .stream()
                .map(Move::toString)
                .toList();

        view.showMessage("Computer is thinking...");

        computerTimer = new Timer(300, event -> {

            computerTimer = null;

            if (version != requestVersion
                    || stopped
                    || !computerTurn()) {
                return;
            }

            SwingWorker<String, Void> worker =
                    new SwingWorker<>() {

                        @Override
                        protected String doInBackground()
                                throws Exception {

                            if ("Easy".equals(opponent)) {

                                if (legalMoves.isEmpty()) {
                                    return "";
                                }

                                int index = ThreadLocalRandom
                                        .current()
                                        .nextInt(legalMoves.size());

                                return legalMoves.get(index);
                            }

                            return chessmasterOpponent
                                    .chooseMoveNotation(
                                            side,
                                            history,
                                            legalMoves
                                    );
                        }

                        @Override
                        protected void done() {

                            if (version != requestVersion
                                    || stopped
                                    || game.isGameOver()
                                    || !computerTurn()
                                    || !opponent.equals(
                                    selectedOpponent())) {
                                return;
                            }

                            try {
                                String notation = get().trim();

                                Optional<Move> computerMove =
                                        game.findLegalMove(notation);

                                if (computerMove.isPresent()
                                        && validator.isValid(
                                        game,
                                        computerMove.get())) {

                                    Move move = computerMove.get();
                                    game.play(move);

                                    view.showMessage(
                                            "Opponent played " + move);

                                    view.render(game);
                                    finishGameIfOver();

                                } else {
                                    view.showMessage(
                                            "Opponent returned no legal move.");
                                }

                            } catch (Exception e) {

                                view.showMessage(
                                        "Opponent error: "
                                                + e.getMessage());

                            } finally {

                                if (version == requestVersion) {
                                    computerThinking = false;
                                }
                            }
                        }
                    };

            worker.execute();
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
                            + " wins.");

        } else if (status == GameStatus.STALEMATE) {
            view.showMessage(
                    "Stalemate. The game is a draw.");
        }

        stopped = true;
        cancelComputerMove();
        view.close();
    }

    public void handle(PlayerAction action) {

        if (stopped || game.isGameOver()) {
            return;
        }

        if (action instanceof PlayerAction.Move
                && (computerThinking || computerTurn())) {
            return;
        }

        boolean playedMove = false;

        switch (action) {

            case PlayerAction.Move moveAction -> {

                String notation = moveAction.notation();

                Optional<Move> move =
                        game.findLegalMove(notation);

                if (move.isEmpty()
                        && notation.length() == 4) {

                    PieceType choice =
                            view.promotionChoice(game);

                    String promotionNotation =
                            notation
                                    + Character.toLowerCase(
                                    choice.symbol());

                    move = game.findLegalMove(
                            promotionNotation);
                }

                if (move.isPresent()) {

                    game.play(move.get());
                    playedMove = true;

                } else {

                    view.showMessage(
                            "Not a legal move: '"
                                    + notation + "'.");
                }
            }

            case PlayerAction.Undo ignored -> {

                boolean wasThinking = computerThinking;

                cancelComputerMove();

                if (game.undoLastMove().isEmpty()) {

                    view.showMessage("Nothing to undo.");

                } else if (computerMode()
                        && !wasThinking
                        && game.sideToMove() == Color.BLACK) {

                    game.undoLastMove();
                }

                // If Undo leaves Black to move, start
                // a new opponent request.
                if (!stopped && computerTurn()) {
                    scheduleComputerMove();
                }
            }

            case PlayerAction.ShowMoves ignored -> {

                List<String> moves =
                        game.legalMoves()
                                .stream()
                                .map(Move::toString)
                                .sorted()
                                .toList();

                view.showMessage(
                        moves.size()
                                + " legal moves: "
                                + String.join(" ", moves));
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

        if (!stopped && playedMove) {
            scheduleComputerMove();
        }
    }
}
