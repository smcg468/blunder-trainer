package io.github.smcg468.blundertrainer.engine;

import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.game.Game;
import io.github.smcg468.blundertrainer.engine.model.Blunder;
import io.github.smcg468.blundertrainer.engine.model.Evaluation;
import io.github.smcg468.blundertrainer.engine.model.Position;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;

public class GameAnalyser {

    private static final int THINKING_TIME_MILLIS = 200;
    private static final int CONFIRMATION_TIME_MILLIS = 1_000;

    private final StockfishEngine engine;

    public GameAnalyser(StockfishEngine engine) {
        this.engine = engine;
    }

    public List<Blunder> findPlayerBlunders(Game game, String username) throws IOException {
        Side player = findPlayerSide(game, username);
        List<Position> positions = new GameReader().readGame(game);
        List<Blunder> suspectedBlunders =
                new BlunderFinder().findBlunders(positions, evaluateEachPosition(positions), player);
        return confirmWithLongerSearch(suspectedBlunders);
    }

    static Side findPlayerSide(Game game, String username) {
        String white = game.getWhitePlayer().getName();
        String black = game.getBlackPlayer().getName();
        if (username.equalsIgnoreCase(white)) {
            return Side.WHITE;
        }
        if (username.equalsIgnoreCase(black)) {
            return Side.BLACK;
        }
        throw new IllegalArgumentException(username + " did not play in " + white + " v " + black);
    }

    private List<Blunder> confirmWithLongerSearch(List<Blunder> suspectedBlunders) throws IOException {
        List<Blunder> confirmedBlunders = new ArrayList<>();
        for (Blunder suspectedBlunder : suspectedBlunders) {
            SequencedMap<String, Evaluation> evaluationsByMove = engine.evaluateEveryMoveBestFirst(
                    suspectedBlunder.position().fenBefore(), CONFIRMATION_TIME_MILLIS);
            new BlunderConfirmer().confirmBlunder(suspectedBlunder, evaluationsByMove)
                    .ifPresent(confirmedBlunders::add);
        }
        return confirmedBlunders;
    }

    private Map<String, Evaluation> evaluateEachPosition(List<Position> positions) throws IOException {
        Map<String, Evaluation> evaluationsByFen = new HashMap<>();
        for (Position position : positions) {
            for (String fen : List.of(position.fenBefore(), position.fenAfter())) {
                if (!evaluationsByFen.containsKey(fen)) {
                    evaluationsByFen.put(fen, engine.evaluate(fen, THINKING_TIME_MILLIS));
                }
            }
        }
        return evaluationsByFen;
    }
}
