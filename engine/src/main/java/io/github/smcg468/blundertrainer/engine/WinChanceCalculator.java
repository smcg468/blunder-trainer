package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.Side;
import io.github.smcg468.blundertrainer.engine.model.Evaluation;

public class WinChanceCalculator {

    private static final double LICHESS_CENTIPAWN_WEIGHT = 0.00368208;

    public double playerWinChance(Evaluation evaluation, Side sideToMove, Side player) {
        double sideToMoveWinChance = sideToMoveWinChance(evaluation);
        return sideToMove == player ? sideToMoveWinChance : 100 - sideToMoveWinChance;
    }

    private static double sideToMoveWinChance(Evaluation evaluation) {
        if (evaluation.sideToMoveMateInMoves().isPresent()) {
            return evaluation.sideToMoveMateInMoves().getAsInt() > 0 ? 100 : 0;
        }
        int centipawns = evaluation.sideToMoveCentipawns().orElseThrow();
        return 100 / (1 + Math.exp(-LICHESS_CENTIPAWN_WEIGHT * centipawns));
    }
}
