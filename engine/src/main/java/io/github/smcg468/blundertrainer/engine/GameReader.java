package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.Board;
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
            Position position = new Position(
                    board.getMoveCounter(),
                    board.getSideToMove(),
                    board.getFen(),
                    move.toString()
            );
            positions.add(position);
            board.doMove(move);
        }
        return positions;
    }
}