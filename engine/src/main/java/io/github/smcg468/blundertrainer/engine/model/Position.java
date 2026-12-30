package io.github.smcg468.blundertrainer.engine.model;

import com.github.bhlangonijr.chesslib.Side;

public record Position(int moveNumber, Side side, String fenBefore, String movePlayed, String fenAfter) {}
