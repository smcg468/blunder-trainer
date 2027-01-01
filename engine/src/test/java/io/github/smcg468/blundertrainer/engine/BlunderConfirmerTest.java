package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.bhlangonijr.chesslib.Side;
import io.github.smcg468.blundertrainer.engine.model.Blunder;
import io.github.smcg468.blundertrainer.engine.model.Evaluation;
import io.github.smcg468.blundertrainer.engine.model.Position;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.SequencedMap;
import org.junit.jupiter.api.Test;

class BlunderConfirmerTest {

    private static final double TOLERANCE = 0.01;
    private static final Position POSITION = new Position(1, Side.BLACK, "before", "a7a6", "after");
    private static final Blunder SUSPECTED_BLUNDER = new Blunder(POSITION, "e7e5", 60, 35, List.of());

    private final BlunderConfirmer confirmer = new BlunderConfirmer();

    @Test
    void replacesTheQuickSearchResultsWithTheLongerSearch() {
        Blunder blunder = confirmer.confirmBlunder(SUSPECTED_BLUNDER, bestFirst(
                centipawns(300, "d7d5"),
                centipawns(170, "c7c5"),
                centipawns(100, "e7e5"),
                centipawns(-200, "a7a6"))).orElseThrow();

        assertEquals(POSITION, blunder.position());
        assertEquals("d7d5", blunder.bestMove());
        assertEquals(List.of("d7d5", "c7c5"), blunder.acceptableMoves());
        assertEquals(75.11, blunder.playerWinChanceBefore(), TOLERANCE);
        assertEquals(32.38, blunder.playerWinChanceAfter(), TOLERANCE);
    }

    @Test
    void dropsABlunderWhenTheMovePlayedIsWithinTenPointsOfTheBest() {
        assertEquals(Optional.empty(), confirmer.confirmBlunder(SUSPECTED_BLUNDER, bestFirst(
                centipawns(300, "d7d5"),
                centipawns(170, "a7a6"),
                centipawns(-200, "e7e5"))));
    }

    @Test
    void neverAcceptsTheMovePlayedWhenItIsJustOverTenPointsWorse() {
        Blunder blunder = confirmer.confirmBlunder(SUSPECTED_BLUNDER, bestFirst(
                centipawns(300, "d7d5"),
                centipawns(165, "a7a6"))).orElseThrow();

        assertEquals(List.of("d7d5"), blunder.acceptableMoves());
    }

    @Test
    void keepsTheBlunderWhenTheLongerSearchDoesNotListTheMovePlayed() {
        Blunder blunder = confirmer.confirmBlunder(SUSPECTED_BLUNDER, bestFirst(
                centipawns(300, "d7d5"))).orElseThrow();

        assertEquals("d7d5", blunder.bestMove());
        assertEquals(75.11, blunder.playerWinChanceBefore(), TOLERANCE);
        assertEquals(35, blunder.playerWinChanceAfter());
    }

    @Test
    void dropsABlunderWhenEveryMoveLeadsToBeingMated() {
        assertEquals(Optional.empty(), confirmer.confirmBlunder(SUSPECTED_BLUNDER, bestFirst(
                mateInMoves(-5, "d7d5"),
                mateInMoves(-3, "e7e5"),
                mateInMoves(-1, "a7a6"))));
    }

    private static SequencedMap<String, Evaluation> bestFirst(Evaluation... evaluations) {
        SequencedMap<String, Evaluation> evaluationsByMove = new LinkedHashMap<>();
        for (Evaluation evaluation : evaluations) {
            evaluationsByMove.put(evaluation.bestMove().orElseThrow(), evaluation);
        }
        return evaluationsByMove;
    }

    private static Evaluation centipawns(int sideToMoveCentipawns, String move) {
        return new Evaluation(OptionalInt.of(sideToMoveCentipawns), OptionalInt.empty(), Optional.of(move));
    }

    private static Evaluation mateInMoves(int sideToMoveMateInMoves, String move) {
        return new Evaluation(OptionalInt.empty(), OptionalInt.of(sideToMoveMateInMoves), Optional.of(move));
    }
}
