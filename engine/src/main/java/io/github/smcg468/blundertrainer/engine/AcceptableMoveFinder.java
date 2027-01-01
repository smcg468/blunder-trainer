package io.github.smcg468.blundertrainer.engine;

import io.github.smcg468.blundertrainer.engine.model.Evaluation;

import java.util.List;
import java.util.Map;
import java.util.SequencedMap;

public class AcceptableMoveFinder {

    private static final double ACCEPTABLE_WIN_CHANCE_DROP = 10;

    private final WinChanceCalculator winChanceCalculator = new WinChanceCalculator();

    public List<String> findAcceptableMoves(SequencedMap<String, Evaluation> evaluationsByMoveBestFirst) {
        double bestWinChance = calculateWinChance(evaluationsByMoveBestFirst.firstEntry().getValue());
        return evaluationsByMoveBestFirst.entrySet().stream()
                .filter(entry -> bestWinChance - calculateWinChance(entry.getValue()) <= ACCEPTABLE_WIN_CHANCE_DROP)
                .map(Map.Entry::getKey)
                .toList();
    }

    private double calculateWinChance(Evaluation evaluation) {
        return winChanceCalculator.sideToMoveWinChance(evaluation);
    }
}
