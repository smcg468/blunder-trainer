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
}
