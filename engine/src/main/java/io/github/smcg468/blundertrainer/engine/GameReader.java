package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.game.Game;
import com.github.bhlangonijr.chesslib.move.Move;
import io.github.smcg468.blundertrainer.engine.model.Position;

import java.util.ArrayList;
import java.util.List;

public class GameReader {

    public List<Position> readGame(Game game) {
        Board board = new Board();
        List<Position> positions = new ArrayList<>();

        for (Move move : game.getHalfMoves()) {
            int moveNumber = board.getMoveCounter();
            Side side = board.getSideToMove();
            String fenBefore = board.getFen();
            board.doMove(move);
            positions.add(new Position(moveNumber, side, fenBefore, move.toString(), board.getFen()));
        }
        return positions;
    }
}