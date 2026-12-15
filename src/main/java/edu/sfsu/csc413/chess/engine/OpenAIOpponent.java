
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class OpenAIOpponent implements ComputerOpponent {

    private final OpenAIChessService service =
            new OpenAIChessService();

    public String chooseMoveNotation(
            String side,
            String history,
            List<String> legalMoves) throws Exception {

        if (legalMoves.isEmpty()) {
            return "";
        }

        StringBuilder numberedMoves = new StringBuilder();

        for (int i = 0; i < legalMoves.size(); i++) {
            numberedMoves.append(i)
                    .append(" = ")
                    .append(legalMoves.get(i))
                    .append("\n");
        }

        String prompt = """
                You are CHESSMASTER, an extremely strong
                chess opponent.

                Your goal is to defeat the human player.

                DIFFICULTY: MAXIMUM

                CHESS STRATEGY:
                - Look for forced checkmates first.
                - Prevent the opponent's immediate threats.
                - Calculate tactical combinations.
                - Look for forks, pins, skewers, and sacrifices.
                - Protect your king.
                - Develop pieces efficiently.
                - Control the center.
                - Avoid losing material unnecessarily.
                - Create strong positional advantages.
                - Play accurate endgames.

                IMPORTANT CHESS RULES:
                The Java chess engine controls ALL legal moves.

                You are NOT allowed to invent a move.
                You MUST choose from the numbered list below.

                Your side:
                %s

                Move history:
                %s

                AVAILABLE LEGAL MOVES:
                %s

                RESPONSE FORMAT:
                Return ONLY ONE NUMBER from the list.

                Example:
                3

                Do not return chess notation.
                Do not include explanations.
                Do not include any other text.
                """.formatted(
                side,
                history.isBlank() ? "No moves yet" : history,
                numberedMoves.toString()
        );

        String response = service.chooseChessMove(prompt).trim();

        // Reject invalid replies so the controller can show the fallback.
        if (response.matches("[0-9]+")) {
            try {
                int index = Integer.parseInt(response);
                if (index < legalMoves.size()) {
                    return legalMoves.get(index);
                }
            } catch (NumberFormatException ignored) {
                // The number was too large to be a move index.
            }
        }
        return "";
    }

    @Override
    public Optional<Move> chooseMove(Game game) {

        List<String> legalMoves = game.legalMoves()
                .stream()
                .map(Move::toString)
                .toList();

        String history = game.history()
                .stream()
                .map(Move::toString)
                .collect(Collectors.joining(" "));

        try {
            String notation = chooseMoveNotation(
                    game.sideToMove().toString(),
                    history,
                    legalMoves
            );

            return game.findLegalMove(notation);

        } catch (Exception e) {
            System.err.println(
                    "AI Chessmaster error: " + e.getMessage()
            );

            return Optional.empty();
        }
    }
}
