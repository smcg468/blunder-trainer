package io.github.smcg468.blundertrainer.engine.model;

public record Blunder(
        Position position,
        String bestMove,
        double playerWinChanceBefore,
        double playerWinChanceAfter
) {}
