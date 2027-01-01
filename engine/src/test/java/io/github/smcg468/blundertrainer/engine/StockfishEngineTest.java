package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import io.github.smcg468.blundertrainer.engine.model.Evaluation;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.SequencedMap;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Tag("stockfish")
@Timeout(10)
class StockfishEngineTest {

    private static final int THINKING_TIME_MILLIS = 200;
    private static final String WHITE_MATES_ON_THE_BACK_RANK = "6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1";
    private static final String BLACK_IS_CHECKMATED = "7k/5KQ1/8/8/8/8/8/8 b - - 0 1";

    private StockfishEngine engine;

    @BeforeEach
    void startEngine() throws Exception {
        engine = new StockfishEngine();
    }

    @AfterEach
    void stopEngine() throws Exception {
        engine.close();
    }

    @Test
    void findsMateInOne() throws Exception {
        Evaluation evaluation = engine.evaluate(WHITE_MATES_ON_THE_BACK_RANK, THINKING_TIME_MILLIS);

        assertEquals(OptionalInt.of(1), evaluation.sideToMoveMateInMoves());
        assertEquals(OptionalInt.empty(), evaluation.sideToMoveCentipawns());
        assertEquals(Optional.of("a1a8"), evaluation.bestMove());
    }

    @Test
    void scoresANormalPositionFromTheSideToMove() throws Exception {
        String blackToMoveWithoutAQueen = "rnb1kbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR b KQkq - 0 1";

        Evaluation evaluation = engine.evaluate(blackToMoveWithoutAQueen, THINKING_TIME_MILLIS);

        int centipawns = evaluation.sideToMoveCentipawns().orElseThrow();
        assertTrue(centipawns < -300, "Expected a clearly losing score for Black but was " + centipawns);
        assertEquals(OptionalInt.empty(), evaluation.sideToMoveMateInMoves());
        assertTrue(legalMoves(blackToMoveWithoutAQueen).contains(evaluation.bestMove().orElseThrow()));
    }

    @Test
    void reportsMateInZeroAndNoBestMoveWhenAlreadyCheckmated() throws Exception {
        Evaluation evaluation = engine.evaluate(BLACK_IS_CHECKMATED, THINKING_TIME_MILLIS);

        assertEquals(OptionalInt.of(0), evaluation.sideToMoveMateInMoves());
        assertEquals(OptionalInt.empty(), evaluation.sideToMoveCentipawns());
        assertEquals(Optional.empty(), evaluation.bestMove());
    }

    @Test
    void keepsResultsSeparateWhenEvaluatingSeveralPositions() throws Exception {
        Evaluation mateInOne = engine.evaluate(WHITE_MATES_ON_THE_BACK_RANK, THINKING_TIME_MILLIS);
        Evaluation checkmated = engine.evaluate(BLACK_IS_CHECKMATED, THINKING_TIME_MILLIS);

        assertEquals(Optional.of("a1a8"), mateInOne.bestMove());
        assertEquals(OptionalInt.of(0), checkmated.sideToMoveMateInMoves());
        assertEquals(Optional.empty(), checkmated.bestMove());
    }

    @Test
    void reportsNegativeMateWhenTheSideToMoveIsBeingMated() throws Exception {
        String blackIsMatedInTwo = "7k/8/5K2/8/8/8/8/Q7 b - - 0 1";

        Evaluation evaluation = engine.evaluate(blackIsMatedInTwo, THINKING_TIME_MILLIS);

        assertEquals(OptionalInt.of(-2), evaluation.sideToMoveMateInMoves());
        assertEquals(OptionalInt.empty(), evaluation.sideToMoveCentipawns());
        assertTrue(legalMoves(blackIsMatedInTwo).contains(evaluation.bestMove().orElseThrow()));
    }

    @Test
    void reportsZeroCentipawnsAndNoBestMoveInStalemate() throws Exception {
        String blackIsStalemated = "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1";

        Evaluation evaluation = engine.evaluate(blackIsStalemated, THINKING_TIME_MILLIS);

        assertEquals(OptionalInt.of(0), evaluation.sideToMoveCentipawns());
        assertEquals(OptionalInt.empty(), evaluation.sideToMoveMateInMoves());
        assertEquals(Optional.empty(), evaluation.bestMove());
    }

    @Test
    void evaluatesEveryLegalMoveBestFirst() throws Exception {
        SequencedMap<String, Evaluation> evaluationsByMove =
                engine.evaluateEveryMoveBestFirst(WHITE_MATES_ON_THE_BACK_RANK, THINKING_TIME_MILLIS);

        assertEquals(Set.copyOf(legalMoves(WHITE_MATES_ON_THE_BACK_RANK)), evaluationsByMove.keySet());
        assertEquals("a1a8", evaluationsByMove.firstEntry().getKey());
        assertEquals(OptionalInt.of(1), evaluationsByMove.get("a1a8").sideToMoveMateInMoves());
        assertTrue(evaluationsByMove.get("a1a7").sideToMoveMateInMoves().orElse(0) != 1);
    }

    @Test
    void evaluatesNormallyAfterEvaluatingEveryMove() throws Exception {
        engine.evaluateEveryMoveBestFirst(WHITE_MATES_ON_THE_BACK_RANK, THINKING_TIME_MILLIS);

        Evaluation evaluation = engine.evaluate(WHITE_MATES_ON_THE_BACK_RANK, THINKING_TIME_MILLIS);

        assertEquals(OptionalInt.of(1), evaluation.sideToMoveMateInMoves());
        assertEquals(Optional.of("a1a8"), evaluation.bestMove());
    }

    @Test
    void failsAndKillsStockfishWhenItFreezes() throws Exception {
        ProcessHandle stockfish = runningStockfish();
        try {
            freeze(stockfish);

            assertTimeoutPreemptively(Duration.ofSeconds(8), () ->
                    assertThrows(IOException.class, () ->
                            engine.evaluate(WHITE_MATES_ON_THE_BACK_RANK, THINKING_TIME_MILLIS)));

            assertFalse(stockfish.isAlive());
        } finally {
            stockfish.destroyForcibly();
        }
    }

    private static ProcessHandle runningStockfish() {
        List<ProcessHandle> running = ProcessHandle.current().children()
                .filter(child -> child.info().command().orElse("").endsWith("stockfish"))
                .toList();
        assertEquals(1, running.size());
        return running.getFirst();
    }

    private static void freeze(ProcessHandle process) throws Exception {
        int exitCode = new ProcessBuilder("kill", "-STOP", String.valueOf(process.pid())).start().waitFor();
        assertEquals(0, exitCode);
    }

    private static List<String> legalMoves(String fen) {
        Board board = new Board();
        board.loadFromFen(fen);
        return board.legalMoves().stream().map(Move::toString).toList();
    }
}
