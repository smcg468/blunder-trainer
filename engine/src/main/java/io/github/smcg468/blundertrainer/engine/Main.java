package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.game.Game;
import com.github.bhlangonijr.chesslib.pgn.PgnHolder;
import io.github.smcg468.blundertrainer.engine.model.Position;

import java.util.List;

public class Main {
    static void main(String[] args) throws Exception {
        PgnHolder pgn = new PgnHolder("games/december.pgn");
        pgn.loadPgn();
        Game game = pgn.getGames().get(0);

        List<Position> positions = new GameReader().readGame(game);
        positions.forEach(System.out::println);
        System.out.println("Positions: " + positions.size());
    }
}
