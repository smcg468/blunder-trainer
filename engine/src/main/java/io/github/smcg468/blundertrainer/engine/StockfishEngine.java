package io.github.smcg468.blundertrainer.engine;

import io.github.smcg468.blundertrainer.engine.model.Evaluation;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.SequencedMap;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class StockfishEngine implements AutoCloseable {

    private static final String STOCKFISH_PATH = "/opt/homebrew/bin/stockfish";
    private static final int RESPONSE_ALLOWANCE_MILLIS = 5_000;
    private static final int MAX_RANKED_MOVES = 256;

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
        List<String> searchOutput = runSearch(fen, thinkingTimeMillis);

        OptionalInt centipawns = OptionalInt.empty();
        OptionalInt mateInMoves = OptionalInt.empty();
        for (String line : searchOutput) {
            if (hasExactScore(line)) {
                centipawns = parseScoreValue("cp", line);
                mateInMoves = parseScoreValue("mate", line);
            }
        }
        return new Evaluation(centipawns, mateInMoves, parseBestMove(searchOutput.getLast()));
    }

    public SequencedMap<String, Evaluation> evaluateEveryMoveBestFirst(String fen, int thinkingTimeMillis) throws IOException {
        sendCommand("setoption name MultiPV value " + MAX_RANKED_MOVES);
        List<String> searchOutput = runSearch(fen, thinkingTimeMillis);
        sendCommand("setoption name MultiPV value 1");

        SortedMap<Integer, Evaluation> latestEvaluationsByRank = new TreeMap<>();
        for (String line : searchOutput) {
            Optional<String> rank = parseWordAfter("multipv", line);
            if (rank.isPresent() && hasExactScore(line)) {
                latestEvaluationsByRank.put(Integer.parseInt(rank.get()), new Evaluation(
                        parseScoreValue("cp", line), parseScoreValue("mate", line), parseWordAfter("pv", line)));
            }
        }

        SequencedMap<String, Evaluation> evaluationsByMove = new LinkedHashMap<>();
        for (Evaluation evaluation : latestEvaluationsByRank.values()) {
            evaluationsByMove.put(evaluation.bestMove().orElseThrow(), evaluation);
        }
        return evaluationsByMove;
    }

    @Override
    public void close() {
        process.destroyForcibly();
        process.onExit().join();
    }

    private List<String> runSearch(String fen, int thinkingTimeMillis) throws IOException {
        CompletableFuture<Void> timeout = killStockfishAfter((long) thinkingTimeMillis + RESPONSE_ALLOWANCE_MILLIS);
        try {
            sendCommand("position fen " + fen);
            sendCommand("go movetime " + thinkingTimeMillis);

            List<String> searchOutput = new ArrayList<>();
            do {
                searchOutput.add(readLine());
            } while (!searchOutput.getLast().startsWith("bestmove "));
            return searchOutput;
        } finally {
            timeout.cancel(false);
        }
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
        return parseWordAfter(scoreType, line).stream().mapToInt(Integer::parseInt).findFirst();
    }

    private static Optional<String> parseWordAfter(String label, String line) {
        List<String> words = List.of(line.split(" "));
        int labelIndex = words.indexOf(label);
        return labelIndex == -1 ? Optional.empty() : Optional.of(words.get(labelIndex + 1));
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
