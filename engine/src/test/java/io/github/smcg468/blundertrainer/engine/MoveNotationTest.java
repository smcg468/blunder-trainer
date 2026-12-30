package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MoveNotationTest {

    @Test
    void namesThePieceExceptForPawns() {
        String blackToMove = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 3 3";

        assertEquals("Nf6", MoveNotation.toStandardNotation(blackToMove, "g8f6"));
        assertEquals("g6", MoveNotation.toStandardNotation(blackToMove, "g7g6"));
    }

    @Test
    void marksCapturesAndCheckmate() {
        assertEquals("Qxf7#", MoveNotation.toStandardNotation(
                "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4", "h5f7"));
    }

    @Test
    void writesCastling() {
        assertEquals("O-O", MoveNotation.toStandardNotation("4k3/8/8/8/8/8/8/4K2R w K - 0 1", "e1g1"));
    }

    @Test
    void writesPromotion() {
        assertEquals("a8=Q", MoveNotation.toStandardNotation("8/P6k/8/8/8/8/8/K7 w - - 0 1", "a7a8q"));
    }

    @Test
    void saysWhichPieceMovedWhenTwoCouldReachTheSquare() {
        assertEquals("Nbd2", MoveNotation.toStandardNotation("4k3/8/8/8/8/5N2/8/1N2K3 w - - 0 1", "b1d2"));
    }
}
