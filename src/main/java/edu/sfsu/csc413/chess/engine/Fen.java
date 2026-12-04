package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

public final class Fen {

    private Fen() {
    }

    public static Game load(String fen) {
        String[] fields = fen.trim().split("\\s+");

        Color color = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException("Invalid color");
        };

        Game game = new Game(BoardFactory.fromFen(fen), color);
        game.setCastlingRights(fields[2]);
        game.setEnPassantTarget(
                fields[3].equals("-")
                        ? null
                        : Position.parse(fields[3]));
        return game;
    }
}
