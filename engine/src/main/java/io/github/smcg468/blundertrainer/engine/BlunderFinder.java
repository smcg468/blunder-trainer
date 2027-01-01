package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.Side;
import io.github.smcg468.blundertrainer.engine.model.Blunder;
import io.github.smcg468.blundertrainer.engine.model.Evaluation;
import io.github.smcg468.blundertrainer.engine.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BlunderFinder {

    private static final double BLUNDER_WIN_CHANCE_DROP = 20;

    private final WinChanceCalculator winChanceCalculator = new WinChanceCalculator();

    public List<Blunder> findBlunders(List<Position> positions, Map<String, Evaluation> evaluationsByFen, Side player) {
        List<Blunder> blunders = new ArrayList<>();

        for (Position position : positions) {
            if (position.side() != player) {
                continue;
            }
            Evaluation before = evaluationsByFen.get(position.fenBefore());
            Evaluation after = evaluationsByFen.get(position.fenAfter());
            String bestMove = before.bestMove().orElseThrow();
            double winChanceBefore = winChanceCalculator.playerWinChance(before, player, player);
            double winChanceAfter = winChanceCalculator.playerWinChance(after, player.flip(), player);

            boolean playedBestMove = position.movePlayed().equals(bestMove);
            if (!playedBestMove && winChanceBefore - winChanceAfter >= BLUNDER_WIN_CHANCE_DROP) {
                blunders.add(new Blunder(position, bestMove, winChanceBefore, winChanceAfter, List.of()));
            }
        }
        return blunders;
    }
}
