package io.github.smcg468.blundertrainer.engine.model;

import java.util.Optional;
import java.util.OptionalInt;

public record Evaluation(
        OptionalInt sideToMoveCentipawns,
        OptionalInt sideToMoveMateInMoves,
        Optional<String> bestMove
) {}
