package io.github.smcg468.blundertrainer.engine.model;

import java.util.List;

public record Blunder(
        Position position,
        String bestMove,
        double playerWinChanceBefore,
        double playerWinChanceAfter,
        List<String> acceptableMoves
) {}
