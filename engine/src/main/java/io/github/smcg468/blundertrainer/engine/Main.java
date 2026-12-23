package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.Board;

public class Main {

    public static void main(String[] args) {
        Board board = new Board();
        System.out.println("Starting position: " + board.getFen());
        System.out.println("Legal moves: " + board.legalMoves().size());
    }
}
