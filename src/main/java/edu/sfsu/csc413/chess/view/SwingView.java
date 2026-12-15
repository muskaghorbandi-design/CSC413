
package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashSet;
import java.util.Set;

/** An event-driven board. All component access is confined to Swing's EDT. */
public class SwingView implements BoardView {
    private final JButton[][] squares = new JButton[8][8];
    private final JLabel status = new JLabel(" ");
    private final JLabel message = new JLabel(" ");
    private final JButton undo = new JButton("Undo");
    private final JPanel content = new JPanel(new BorderLayout(8, 8));

    private final JComboBox<String> gameMode =
            new JComboBox<>(new String[]{"Human vs Human", "Human vs Computer", "Human vs AI"});

    private final JComboBox<String> difficulty =
            new JComboBox<>(new String[]{"Easy", "Medium"});

    private JFrame frame;
    private GameController controller;
    private Game game;
    private Position selected;

    private void buildBoard() {
        JPanel board = new JPanel(new GridLayout(8, 8));
        for (int rank = 7; rank >= 0; rank--) {
            for (int file = 0; file < 8; file++) {
                Position position = new Position(file, rank);
                JButton square = new JButton();
                square.setPreferredSize(new Dimension(68, 68));
                square.setFont(new Font(Font.DIALOG, Font.PLAIN, 42));
                square.setMargin(new java.awt.Insets(0, 0, 0, 0));
                square.setOpaque(true);
                square.setBorderPainted(true);
                square.addActionListener(event -> click(position));
                squares[file][rank] = square;
                board.add(square);
            }
        }

        undo.addActionListener(event -> {
            selected = null;
            message.setText(" ");
            controller.handle(new PlayerAction.Undo());
        });

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(message, BorderLayout.CENTER);
        footer.add(undo, BorderLayout.EAST);

        JPanel settings = new JPanel();
        settings.add(new JLabel("Game Mode:"));
        settings.add(gameMode);
        settings.add(new JLabel("Difficulty:"));
        settings.add(difficulty);

        status.setFont(status.getFont().deriveFont(Font.BOLD, 15));
        difficulty.addActionListener(event -> refresh());

        gameMode.addActionListener(event -> {
            message.setText(isAiMode() ? "AI uses OpenAI. If unavailable, Medium plays instead."
                    : "Choose settings before the first move.");
            selected = null;
            if (game != null) {
                refresh();
            }
        });

        JPanel header = new JPanel(new BorderLayout());
        header.add(settings, BorderLayout.NORTH);
        header.add(status, BorderLayout.SOUTH);

        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(header, BorderLayout.NORTH);
        content.add(board, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
    }

    private void click(Position position) {
        if (game == null || game.isGameOver() || controller.computerTurn()) {
            return;
        }

        Piece piece = game.board().pieceAt(position);
        if (position.equals(selected)) {
            selected = null;
            message.setText(" ");
            refresh();
        } else if (piece != null && piece.color() == game.sideToMove()) {
            selected = position;
            message.setText("Selected " + position + "; green squares are legal destinations.");
            refresh();
        } else if (selected != null) {
            String notation = selected.toString() + position;
            selected = null;
            message.setText(" ");
            // BoardView's default promotion choice safely supplies a queen.
            controller.handle(new PlayerAction.Move(notation));
        } else {
            message.setText("Select one of " + game.sideToMove() + "'s pieces first.");
        }
    }

    private void refresh() {
        if (squares[0][0] == null) {
            buildBoard();
        }

        Set<Position> destinations = new HashSet<>();
        if (selected != null) {
            game.legalMoves().stream()
                    .filter(move -> move.from().equals(selected))
                    .forEach(move -> destinations.add(move.to()));
        }

        boolean over = game.isGameOver();
        // Undoing back to the opening position unlocks both settings.
        boolean started = !game.history().isEmpty();
        gameMode.setEnabled(!started && !over);
        difficulty.setEnabled(gameMode.isEnabled() && isComputerMode() && !isAiMode());

        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                Position position = new Position(file, rank);
                Piece piece = game.board().pieceAt(position);
                JButton square = squares[file][rank];

                square.setText(piece == null ? "" : PieceGlyphs.FIGURES.glyphFor(piece));
                square.setForeground(Color.BLACK);
                square.setBackground(destinations.contains(position) ? new Color(144, 223, 142)
                        : (file + rank) % 2 == 0 ? new Color(147, 177, 194)
                        : new Color(245, 240, 225));

                square.setBorder(BorderFactory.createLineBorder(
                        position.equals(selected) ? new Color(255, 188, 35) : Color.DARK_GRAY,
                        position.equals(selected) ? 4 : 1));

                square.setToolTipText(position + (piece == null ? " (empty)"
                        : " " + piece.color() + " " + piece.type()));
                square.getAccessibleContext().setAccessibleName(square.getToolTipText());
            }
        }

        String result = switch (game.status()) {
            case IN_PROGRESS -> "In progress";
            case CHECK -> "Check";
            case CHECKMATE -> "Checkmate. " + game.sideToMove().opposite() + " wins.";
            case STALEMATE -> "Stalemate. The game is a draw.";
        };

        String mode = (String) gameMode.getSelectedItem();
        if (isComputerMode() && !isAiMode()) {
            mode += " (" + getDifficulty() + ")";
        }
        String turn = over ? result : game.sideToMove() + " to move | " + result;
        status.setText(mode + "  |  " + turn);
        undo.setEnabled(!over && started);
    }

    @Override
    public void render(Game game) {
        onEdt(() -> {
            this.game = game;
            selected = null;
            refresh();
        });
    }

    @Override
    public void showMessage(String text) {
        onEdt(() -> message.setText(text));
    }

    @Override
    public void start(GameController controller) {
        onEdt(() -> {
            this.controller = controller;
            this.game = controller.game();
            refresh();

            frame = new JFrame("Chess");
            frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent event) {
                    controller.handle(new PlayerAction.Quit());
                    frame.dispose();
                }
            });

            frame.setContentPane(content);
            frame.pack();
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }

    @Override
    public void close() {
        // The controller calls close on game over too: leave the result visible.
        onEdt(() -> {
            if (frame != null && (game == null || !game.status().isGameOver())) {
                frame.dispose();
            }
        });
    }

    public boolean isComputerMode() {
        return gameMode.getSelectedIndex() != 0;
    }

    public boolean isAiMode() {
        return "Human vs AI".equals(gameMode.getSelectedItem());
    }

    public String getDifficulty() {
        return (String) difficulty.getSelectedItem();
    }

    private static void onEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
