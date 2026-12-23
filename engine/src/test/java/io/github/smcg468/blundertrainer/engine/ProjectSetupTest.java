package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.bhlangonijr.chesslib.Board;
import org.junit.jupiter.api.Test;

class ProjectSetupTest {

    @Test
    void startingPositionHasTwentyLegalMoves() {
        assertEquals(20, new Board().legalMoves().size());
    }
}
