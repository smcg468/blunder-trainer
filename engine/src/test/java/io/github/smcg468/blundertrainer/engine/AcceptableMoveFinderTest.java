package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.smcg468.blundertrainer.engine.model.Evaluation;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.SequencedMap;
import org.junit.jupiter.api.Test;

class AcceptableMoveFinderTest {

    private final AcceptableMoveFinder finder = new AcceptableMoveFinder();

    @Test
    void acceptsMovesWithinTenPointsOfTheBestMove() {
        assertEquals(List.of("e2e4", "d2d4"), finder.findAcceptableMoves(bestFirst(
                centipawns(300, "e2e4"),
                centipawns(170, "d2d4"),
                centipawns(165, "c2c4"),
                centipawns(-200, "a2a3"))));
    }

    @Test
    void acceptsOnlyTheBestMoveWhenNothingElseIsClose() {
        assertEquals(List.of("e2e4"), finder.findAcceptableMoves(bestFirst(
                centipawns(0, "e2e4"),
                centipawns(-400, "d2d4"),
                mateInMoves(-2, "a2a3"))));
    }

    @Test
    void acceptsSlowerMatesAndClearlyWinningMovesAfterTheQuickestMate() {
        assertEquals(List.of("h1h8", "a1a7", "b1b2"), finder.findAcceptableMoves(bestFirst(
                mateInMoves(1, "h1h8"),
                mateInMoves(3, "a1a7"),
                centipawns(900, "b1b2"),
                centipawns(300, "c1c2"))));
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
