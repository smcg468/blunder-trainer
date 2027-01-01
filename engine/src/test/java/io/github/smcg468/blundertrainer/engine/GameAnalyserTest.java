package io.github.smcg468.blundertrainer.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.game.Game;
import com.github.bhlangonijr.chesslib.pgn.PgnHolder;
import io.github.smcg468.blundertrainer.engine.model.Blunder;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class GameAnalyserTest {

    @Test
    void findsThePlayersSideIgnoringCase() {
        Game game = gameWhereBobAllowsMateInOne();

        assertEquals(Side.WHITE, GameAnalyser.findPlayerSide(game, "alice"));
        assertEquals(Side.BLACK, GameAnalyser.findPlayerSide(game, "BOB"));
    }

    @Test
    void rejectsAUsernameThatIsNotInTheGame() {
        Game game = gameWhereBobAllowsMateInOne();

        assertThrows(IllegalArgumentException.class, () -> GameAnalyser.findPlayerSide(game, "Carol"));
    }

    @Test
    @Tag("stockfish")
    @Timeout(20)
    void findsThePlayersBlunderInARealGame() throws Exception {
        try (StockfishEngine engine = new StockfishEngine()) {
            List<Blunder> blunders = new GameAnalyser(engine)
                    .findPlayerBlunders(gameWhereBobAllowsMateInOne(), "Bob");

            assertEquals(1, blunders.size());
            Blunder blunder = blunders.getFirst();
            assertEquals(3, blunder.position().moveNumber());
            assertEquals("g8f6", blunder.position().movePlayed());
            assertNotEquals("g8f6", blunder.bestMove());
            assertEquals(0, blunder.playerWinChanceAfter());
        }
    }

    @Test
    @Tag("stockfish")
    @Timeout(20)
    void acceptsTheBestMoveButNotTheBlunder() throws Exception {
        try (StockfishEngine engine = new StockfishEngine()) {
            Blunder blunder = new GameAnalyser(engine)
                    .findPlayerBlunders(gameWhereBobAllowsMateInOne(), "Bob").getFirst();

            assertFalse(blunder.acceptableMoves().isEmpty());
            assertEquals(blunder.bestMove(), blunder.acceptableMoves().getFirst());
            assertFalse(blunder.acceptableMoves().contains("g8f6"));
        }
    }

    @Test
    @Tag("stockfish")
    @Timeout(20)
    void findsNoBlundersForThePlayerWhoGivesCheckmate() throws Exception {
        try (StockfishEngine engine = new StockfishEngine()) {
            List<Blunder> blunders = new GameAnalyser(engine)
                    .findPlayerBlunders(gameWhereBobAllowsMateInOne(), "Alice");

            assertEquals(List.of(), blunders);
        }
    }

    private static Game gameWhereBobAllowsMateInOne() {
        PgnHolder pgn = new PgnHolder("");
        pgn.loadPgn("""
                [Event "Test"]
                [White "Alice"]
                [Black "Bob"]
                [Result "1-0"]

                1. e4 e5 2. Qh5 Nc6 3. Bc4 Nf6 4. Qxf7# 1-0
                """);
        return pgn.getGames().getFirst();
    }
}
