package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.bhlangonijr.chesslib.pgn.PgnHolder;
import java.util.List;

import io.github.smcg468.blundertrainer.engine.model.Position;
import org.junit.jupiter.api.Test;

class GameReaderTest {

    @Test
    void recordsThePositionBeforeEachMove() {
        String text = """
                [Event "Test"]
                [White "Alice"]
                [Black "Bob"]
                [Result "1-0"]

                1. e4 e5 2. Qh5 Nc6 3. Bc4 Nf6 4. Qxf7# 1-0
                """;
        PgnHolder pgn = new PgnHolder("");
        pgn.loadPgn(text);

        List<Position> positions = new GameReader().readGame(pgn.getGames().get(0));

        assertEquals(7, positions.size());
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", positions.get(0).fenBefore());
        assertEquals("h5f7", positions.get(6).movePlayed());
    }

    @Test
    void recordsThePositionAfterEachMoveIncludingTheLast() {
        PgnHolder pgn = new PgnHolder("");
        pgn.loadPgn("""
                [Event "Test"]
                [White "Alice"]
                [Black "Bob"]
                [Result "1-0"]

                1. e4 e5 2. Qh5 Nc6 3. Bc4 Nf6 4. Qxf7# 1-0
                """);

        List<Position> positions = new GameReader().readGame(pgn.getGames().get(0));

        assertEquals(positions.get(1).fenBefore(), positions.get(0).fenAfter());
        assertEquals("r1bqkb1r/pppp1Qpp/2n2n2/4p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 4", positions.get(6).fenAfter());
    }
}
