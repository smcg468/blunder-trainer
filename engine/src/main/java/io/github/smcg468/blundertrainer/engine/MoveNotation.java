package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;

public class MoveNotation {

    static String toStandardNotation(String fenBefore, String move) {
        Board board = new Board();
        board.loadFromFen(fenBefore);
        MoveList moves = new MoveList(fenBefore);
        moves.add(new Move(move, board.getSideToMove()));
        return moves.toSanArray()[0];
    }
}
