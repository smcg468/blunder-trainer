package io.github.smcg468.blundertrainer.engine;

import io.github.smcg468.blundertrainer.engine.model.Evaluation;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class StockfishEngine implements AutoCloseable {

    private static final String STOCKFISH_PATH = "/opt/homebrew/bin/stockfish";
    private static final int RESPONSE_ALLOWANCE_MILLIS = 5_000;

    private final Process process;
    private final BufferedWriter commands;
    private final BufferedReader output;
    private volatile boolean timedOut;

    public StockfishEngine() throws IOException {
        process = new ProcessBuilder(STOCKFISH_PATH).redirectErrorStream(true).start();
        commands = process.outputWriter();
        output = process.inputReader();

        CompletableFuture<Void> timeout = killStockfishAfter(RESPONSE_ALLOWANCE_MILLIS);
        try {
            sendCommand("uci");
            waitForLine("uciok");
            sendCommand("isready");
            waitForLine("readyok");
        } finally {
            timeout.cancel(false);
        }
    }

    public Evaluation evaluate(String fen, int thinkingTimeMillis) throws IOException {
        CompletableFuture<Void> timeout = killStockfishAfter((long) thinkingTimeMillis + RESPONSE_ALLOWANCE_MILLIS);
        try {
            return runSearch(fen, thinkingTimeMillis);
        } finally {
            timeout.cancel(false);
        }
    }

    @Override
    public void close() {
        process.destroyForcibly();
        process.onExit().join();
    }

    private Evaluation runSearch(String fen, int thinkingTimeMillis) throws IOException {
        sendCommand("position fen " + fen);
        sendCommand("go movetime " + thinkingTimeMillis);

        OptionalInt centipawns = OptionalInt.empty();
        OptionalInt mateInMoves = OptionalInt.empty();
        String line = readLine();
        while (!line.startsWith("bestmove ")) {
            if (hasExactScore(line)) {
                centipawns = parseScoreValue("cp", line);
                mateInMoves = parseScoreValue("mate", line);
            }
            line = readLine();
        }
        return new Evaluation(centipawns, mateInMoves, parseBestMove(line));
    }

    private CompletableFuture<Void> killStockfishAfter(long timeoutMillis) {
        return CompletableFuture.runAsync(() -> {
            timedOut = true;
            process.destroyForcibly();
        }, CompletableFuture.delayedExecutor(timeoutMillis, TimeUnit.MILLISECONDS));
    }

    private static boolean hasExactScore(String line) {
        return line.startsWith("info ")
                && line.contains(" score ")
                && !line.contains(" lowerbound ")
                && !line.contains(" upperbound ");
    }

    private static OptionalInt parseScoreValue(String scoreType, String line) {
        List<String> words = List.of(line.split(" "));
        int scoreTypeIndex = words.indexOf(scoreType);
        return scoreTypeIndex == -1
                ? OptionalInt.empty()
                : OptionalInt.of(Integer.parseInt(words.get(scoreTypeIndex + 1)));
    }

    private static Optional<String> parseBestMove(String line) {
        String move = line.split(" ")[1];
        return move.equals("(none)") ? Optional.empty() : Optional.of(move);
    }

    private void sendCommand(String command) throws IOException {
        commands.write(command);
        commands.newLine();
        commands.flush();
    }

    private void waitForLine(String expectedLine) throws IOException {
        while (!readLine().equals(expectedLine)) {
        }
    }

    private String readLine() throws IOException {
        String line = output.readLine();
        if (line == null) {
            close();
            throw new IOException(timedOut ? "Stockfish timed out" : "Stockfish stopped unexpectedly");
        }
        return line;
    }
}
