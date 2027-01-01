package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.bhlangonijr.chesslib.Side;
import io.github.smcg468.blundertrainer.engine.model.Blunder;
import io.github.smcg468.blundertrainer.engine.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void usesTheSingularOnlyForOneBlunder() {
        assertEquals("0 blunders", Main.formatBlunderCount(0));
        assertEquals("1 blunder", Main.formatBlunderCount(1));
        assertEquals("2 blunders", Main.formatBlunderCount(2));
    }

    @Test
    void describesABlunderWithTheBestMoveAndWinChances() {
        String blackToMove = "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 3 3";
        Position position = new Position(3, Side.BLACK, blackToMove, "g8f6", "after");
        Blunder blunder = new Blunder(position, "g7g6", 47.6, 0, List.of("g7g6"));

        assertEquals(
                "Move 3 (Black): played Nf6, best was g6, win chance 48% to 0%",
                Main.formatBlunder(blunder));
    }
}
