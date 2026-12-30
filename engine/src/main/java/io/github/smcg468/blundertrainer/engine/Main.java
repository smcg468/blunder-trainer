package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.game.Game;
import com.github.bhlangonijr.chesslib.pgn.PgnHolder;
import io.github.smcg468.blundertrainer.engine.model.Blunder;

import java.util.List;

public class Main {

    private static final int MAX_GAMES = 20;

    static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage: Main <pgn file> <Chess.com username>");
            return;
        }
        PgnHolder pgn = new PgnHolder(args[0]);
        pgn.loadPgn();
        String username = args[1];

        try (StockfishEngine engine = new StockfishEngine()) {
            GameAnalyser analyser = new GameAnalyser(engine);
            for (Game game : pgn.getGames().stream().limit(MAX_GAMES).toList()) {
                List<Blunder> blunders = analyser.findPlayerBlunders(game, username);
                System.out.printf("%s v %s, %s: %s%n",
                        game.getWhitePlayer().getName(), game.getBlackPlayer().getName(), game.getDate(), formatBlunderCount(blunders.size()));
                blunders.forEach(blunder -> System.out.println("  " + formatBlunder(blunder)));
            }
        }
    }

    static String formatBlunderCount(int count) {
        return count + (count == 1 ? " blunder" : " blunders");
    }

    static String formatBlunder(Blunder blunder) {
        String fenBefore = blunder.position().fenBefore();
        String side = blunder.position().side() == Side.WHITE ? "White" : "Black";
        return "Move %d (%s): played %s, best was %s, win chance %d%% to %d%%".formatted(
                blunder.position().moveNumber(),
                side,
                MoveNotation.toStandardNotation(fenBefore, blunder.position().movePlayed()),
                MoveNotation.toStandardNotation(fenBefore, blunder.bestMove()),
                Math.round(blunder.playerWinChanceBefore()),
                Math.round(blunder.playerWinChanceAfter()));
    }
}
