package edu.sfsu.csc413.chess.engine;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerftTest {

    @ParameterizedTest
    @CsvSource({
        "start, 1, 20",
        "start, 2, 400",
        "start, 3, 8902",
        "start, 4, 197281",
        "kiwipete, 1, 48",
        "kiwipete, 2, 2039",
        "kiwipete, 3, 97862",
        "position3, 1, 14",
        "position3, 2, 191",
        "position3, 3, 2812",
        "position3, 4, 43238"
    })
    void publishedCounts(String position, int depth, long expected) {
        String fen = switch (position) {
            case "start" ->
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
            case "kiwipete" ->
                "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
            case "position3" ->
                "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1";
            default -> throw new IllegalArgumentException(position);
        };

        Game game = Fen.load(fen);
        assertEquals(expected, Perft.count(game, depth));
    }
}
