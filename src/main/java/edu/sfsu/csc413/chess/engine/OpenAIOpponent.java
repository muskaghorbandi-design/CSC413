
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

        System.out.println("AI RESPONSE: [" + response + "]");

        // Accept only a number, optionally surrounded by whitespace.
        Matcher matcher = Pattern.compile("^\\d+$")
                .matcher(response);

        if (matcher.matches()) {
            try {
                int index = Integer.parseInt(response);

                if (index >= 0 && index < legalMoves.size()) {
                    String selectedMove = legalMoves.get(index);

                    System.out.println(
                            "AI SELECTED MOVE: " + selectedMove
                    );

                    return selectedMove;
                }
            } catch (NumberFormatException e) {
                System.out.println(
                        "AI returned a number outside integer range."
                );
            }
        }

        // Never send an invented move to the chess engine.
        // Fall back to the first legal move.
        String fallbackMove = legalMoves.get(0);

        System.out.println(
                "Invalid AI selection. Using legal fallback: "
                        + fallbackMove
        );

        return fallbackMove;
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
