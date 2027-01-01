package io.github.smcg468.blundertrainer.engine;

import io.github.smcg468.blundertrainer.engine.model.Blunder;
import io.github.smcg468.blundertrainer.engine.model.Evaluation;
import io.github.smcg468.blundertrainer.engine.model.Position;

import java.util.List;
import java.util.Optional;
import java.util.SequencedMap;

public class BlunderConfirmer {

    private final AcceptableMoveFinder acceptableMoveFinder = new AcceptableMoveFinder();
    private final WinChanceCalculator winChanceCalculator = new WinChanceCalculator();

    public Optional<Blunder> confirmBlunder(Blunder suspectedBlunder, SequencedMap<String, Evaluation> evaluationsByMoveBestFirst) {
        Position position = suspectedBlunder.position();
        List<String> acceptableMoves = acceptableMoveFinder.findAcceptableMoves(evaluationsByMoveBestFirst);
        if (acceptableMoves.contains(position.movePlayed())) {
            return Optional.empty();
        }

        Evaluation bestMoveEvaluation = evaluationsByMoveBestFirst.firstEntry().getValue();
        Evaluation playedMoveEvaluation = evaluationsByMoveBestFirst.get(position.movePlayed());
        double winChanceAfter = playedMoveEvaluation == null
                ? suspectedBlunder.playerWinChanceAfter()
                : winChanceCalculator.sideToMoveWinChance(playedMoveEvaluation);

        return Optional.of(new Blunder(
                position,
                acceptableMoves.getFirst(),
                winChanceCalculator.sideToMoveWinChance(bestMoveEvaluation),
                winChanceAfter,
                acceptableMoves));
    }
}
