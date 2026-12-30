package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.bhlangonijr.chesslib.Side;
import io.github.smcg468.blundertrainer.engine.model.Evaluation;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class WinChanceCalculatorTest {

    private static final double TOLERANCE = 0.01;

    private final WinChanceCalculator calculator = new WinChanceCalculator();

    @Test
    void evenScoreIsFiftyForEitherPlayer() {
        assertEquals(50, calculator.playerWinChance(centipawns(0), Side.WHITE, Side.WHITE), TOLERANCE);
        assertEquals(50, calculator.playerWinChance(centipawns(0), Side.WHITE, Side.BLACK), TOLERANCE);
    }

    @Test
    void winningScoreFavoursThePlayerWhenItIsTheirMove() {
        assertEquals(75.11, calculator.playerWinChance(centipawns(300), Side.WHITE, Side.WHITE), TOLERANCE);
        assertEquals(75.11, calculator.playerWinChance(centipawns(300), Side.BLACK, Side.BLACK), TOLERANCE);
    }

    @Test
    void winningScoreCountsAgainstThePlayerWhenItIsTheOpponentsMove() {
        assertEquals(24.89, calculator.playerWinChance(centipawns(300), Side.BLACK, Side.WHITE), TOLERANCE);
        assertEquals(24.89, calculator.playerWinChance(centipawns(300), Side.WHITE, Side.BLACK), TOLERANCE);
    }

    @Test
    void forcedMateIsCertainForWhicheverSideHasIt() {
        assertEquals(100, calculator.playerWinChance(mateInMoves(3), Side.WHITE, Side.WHITE));
        assertEquals(0, calculator.playerWinChance(mateInMoves(3), Side.BLACK, Side.WHITE));
        assertEquals(0, calculator.playerWinChance(mateInMoves(-2), Side.WHITE, Side.WHITE));
        assertEquals(100, calculator.playerWinChance(mateInMoves(-2), Side.BLACK, Side.WHITE));
    }

    @Test
    void mateInZeroIsLostForTheSideToMove() {
        assertEquals(0, calculator.playerWinChance(mateInMoves(0), Side.BLACK, Side.BLACK));
        assertEquals(100, calculator.playerWinChance(mateInMoves(0), Side.BLACK, Side.WHITE));
    }

    private static Evaluation centipawns(int sideToMoveCentipawns) {
        return new Evaluation(OptionalInt.of(sideToMoveCentipawns), OptionalInt.empty(), Optional.empty());
    }

    private static Evaluation mateInMoves(int sideToMoveMateInMoves) {
        return new Evaluation(OptionalInt.empty(), OptionalInt.of(sideToMoveMateInMoves), Optional.empty());
    }
}
