package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.bhlangonijr.chesslib.Side;
import io.github.smcg468.blundertrainer.engine.model.Blunder;
import io.github.smcg468.blundertrainer.engine.model.Evaluation;
import io.github.smcg468.blundertrainer.engine.model.Position;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class BlunderFinderTest {

    private static final double TOLERANCE = 0.01;

    private final BlunderFinder finder = new BlunderFinder();

    @Test
    void reportsAMoveThatDropsWinChanceByJustOverTwentyPoints() {
        Position move = new Position(1, Side.WHITE, "before", "a2a3", "after");
        Map<String, Evaluation> evaluationsByFen = Map.of(
                "before", centipawns(300, "e2e4"),
                "after", centipawns(-50, "e7e5"));

        List<Blunder> blunders = finder.findBlunders(List.of(move), evaluationsByFen, Side.WHITE);

        assertEquals(1, blunders.size());
        assertEquals(move, blunders.getFirst().position());
        assertEquals("e2e4", blunders.getFirst().bestMove());
        assertEquals(75.11, blunders.getFirst().playerWinChanceBefore(), TOLERANCE);
        assertEquals(54.59, blunders.getFirst().playerWinChanceAfter(), TOLERANCE);
    }

    @Test
    void ignoresAMoveThatDropsWinChanceByJustUnderTwentyPoints() {
        Position move = new Position(1, Side.WHITE, "before", "a2a3", "after");
        Map<String, Evaluation> evaluationsByFen = Map.of(
                "before", centipawns(300, "e2e4"),
                "after", centipawns(-60, "e7e5"));

        assertEquals(List.of(), finder.findBlunders(List.of(move), evaluationsByFen, Side.WHITE));
    }

    @Test
    void reportsOnlyThePlayersBlundersWhenBothSidesBlunder() {
        Position whiteBlunder = new Position(1, Side.WHITE, "start", "a2a3", "afterWhite");
        Position blackBlunder = new Position(1, Side.BLACK, "afterWhite", "a7a6", "afterBlack");
        List<Position> positions = List.of(whiteBlunder, blackBlunder);
        Map<String, Evaluation> evaluationsByFen = Map.of(
                "start", centipawns(0, "e2e4"),
                "afterWhite", centipawns(500, "e7e5"),
                "afterBlack", centipawns(500, "d2d4"));

        List<Blunder> whiteBlunders = finder.findBlunders(positions, evaluationsByFen, Side.WHITE);
        List<Blunder> blackBlunders = finder.findBlunders(positions, evaluationsByFen, Side.BLACK);

        assertEquals(List.of(whiteBlunder), whiteBlunders.stream().map(Blunder::position).toList());
        assertEquals(List.of(blackBlunder), blackBlunders.stream().map(Blunder::position).toList());
    }

    @Test
    void reportsALastMoveThatThrowsAwayAWinByStalemate() {
        Position move = new Position(60, Side.WHITE, "before", "e7f7", "stalemate");
        Map<String, Evaluation> evaluationsByFen = Map.of(
                "before", new Evaluation(OptionalInt.empty(), OptionalInt.of(1), Optional.of("e7g7")),
                "stalemate", new Evaluation(OptionalInt.of(0), OptionalInt.empty(), Optional.empty()));

        List<Blunder> blunders = finder.findBlunders(List.of(move), evaluationsByFen, Side.WHITE);

        assertEquals(1, blunders.size());
        assertEquals("e7g7", blunders.getFirst().bestMove());
        assertEquals(100, blunders.getFirst().playerWinChanceBefore());
        assertEquals(50, blunders.getFirst().playerWinChanceAfter(), TOLERANCE);
    }

    @Test
    void ignoresADropWhenThePlayerPlayedTheBestMove() {
        Position move = new Position(1, Side.WHITE, "before", "e2e4", "after");
        Map<String, Evaluation> evaluationsByFen = Map.of(
                "before", centipawns(300, "e2e4"),
                "after", centipawns(300, "e7e5"));

        assertEquals(List.of(), finder.findBlunders(List.of(move), evaluationsByFen, Side.WHITE));
    }

    private static Evaluation centipawns(int sideToMoveCentipawns, String bestMove) {
        return new Evaluation(OptionalInt.of(sideToMoveCentipawns), OptionalInt.empty(), Optional.of(bestMove));
    }
}
