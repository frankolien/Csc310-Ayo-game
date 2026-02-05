package com.ayo.controller;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import com.ayo.ai.AITask;
import com.ayo.model.Board;
import com.ayo.model.GameSettings;
import com.ayo.model.GameStats;
import com.ayo.model.Move;
import com.ayo.model.Player;
import com.ayo.view.BoardView;

import javafx.application.Platform;

public class GameController {
    public enum GameMode { VS_AI, TWO_PLAYER }

    private final Board board;
    private final BoardView view;
    private final ExecutorService executor;
    private final GameMode mode;
    private final GameSettings settings;
    private final GameStats stats;

    private boolean gameOver = false;
    private Consumer<GameResult> onGameOver;

    public record GameResult(Player winner, int player1Score, int player2Score, GameMode mode) {}

    public GameController(BoardView view, GameMode mode) {
        this.board = new Board();
        this.view = view;
        this.mode = mode;
        this.settings = GameSettings.getInstance();
        this.stats = GameStats.getInstance();

        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "AI-Thread");
            t.setDaemon(true);
            return t;
        });

        view.setOnPitClick(this::handlePitClick);
        updateView();
        updateTurnLabel();
    }

    private void handlePitClick(int pit) {
        if (gameOver) return;

        Player current = board.getCurrentPlayer();

        // In VS_AI mode, only allow human moves during human's turn
        if (mode == GameMode.VS_AI && current != Player.HUMAN) {
            return;
        }

        // Check if the pit belongs to current player
        if (!current.ownsPit(pit)) {
            view.setStatus("Not your pit! Click one of your pits.");
            return;
        }

        if (!board.isValidMove(pit)) {
            view.setStatus("Invalid move! Choose a pit with seeds.");
            return;
        }

        // Execute move
        Move move = board.makeMove(pit);
        updateView();

        String playerName = getPlayerName(current);
        if (move.seedsCaptured() > 0) {
            view.setStatus(playerName + " captured " + move.seedsCaptured() + " seeds!");
        }

        if (checkGameOver()) {
            return;
        }

        if (mode == GameMode.VS_AI && board.getCurrentPlayer() == Player.AI) {
            startAITurn();
        } else {
            updateTurnLabel();
            highlightCurrentPlayerPits();
        }
    }

    private void startAITurn() {
        view.setEnabled(false);
        view.clearHighlights();
        view.setStatus("Computer is thinking...");

        AITask aiTask = new AITask(board, settings.getAiDepth());

        aiTask.setOnSucceeded(event -> {
            int bestMove = aiTask.getValue();

            if (bestMove >= 0) {
                Move move = board.makeMove(bestMove);
                updateView();

                String status = "Computer played pit " + (bestMove + 1);
                if (move.seedsCaptured() > 0) {
                    status += " and captured " + move.seedsCaptured() + " seeds!";
                }
                view.setStatus(status);

                if (!checkGameOver()) {
                    Platform.runLater(() -> {
                        view.setEnabled(true);
                        highlightCurrentPlayerPits();
                        updateTurnLabel();
                    });
                }
            }
        });

        aiTask.setOnFailed(event -> {
            Platform.runLater(() -> {
                view.setStatus("AI error! Game ended.");
                gameOver = true;
            });
        });

        executor.submit(aiTask);
    }

    private boolean checkGameOver() {
        if (board.isGameOver()) {
            gameOver = true;
            board.collectRemainingSeeds();
            updateView();

            Player winner = board.getWinner();
            int p1Score = board.getHumanScore();
            int p2Score = board.getAiScore();

            String result;
            String p1Name = getPlayerName(Player.HUMAN);
            String p2Name = getPlayerName(Player.AI);

            if (winner == Player.HUMAN) {
                result = p1Name + " wins! " + p1Score + " - " + p2Score;
            } else if (winner == Player.AI) {
                result = p2Name + " wins! " + p2Score + " - " + p1Score;
            } else {
                result = "It's a draw! " + p1Score + " - " + p2Score;
            }

            // Record stats
            if (mode == GameMode.VS_AI) {
                if (winner == Player.HUMAN) {
                    stats.recordWinVsAi(true);
                } else if (winner == Player.AI) {
                    stats.recordWinVsAi(false);
                } else {
                    stats.recordDrawVsAi();
                }
            } else {
                int winnerNum = winner == Player.HUMAN ? 1 : (winner == Player.AI ? 2 : 0);
                stats.recordLocalGameResult(winnerNum);
            }

            view.setStatus(result);
            view.setEnabled(false);
            view.clearHighlights();

            if (onGameOver != null) {
                GameResult gameResult = new GameResult(winner, p1Score, p2Score, mode);
                Platform.runLater(() -> onGameOver.accept(gameResult));
            }

            return true;
        }
        return false;
    }

    private void updateView() {
        view.update(board);
    }

    private void highlightCurrentPlayerPits() {
        view.clearHighlights();
        view.highlightValidMoves(board.getValidMoves());
    }

    private void updateTurnLabel() {
        Player current = board.getCurrentPlayer();
        String name = getPlayerName(current);
        view.setStatus(name + "'s turn - click a pit to play");
    }

    private String getPlayerName(Player player) {
        if (mode == GameMode.VS_AI) {
            return player == Player.HUMAN ? settings.getPlayer1Name() : "Computer";
        } else {
            return player == Player.HUMAN ? settings.getPlayer1Name() : settings.getPlayer2Name();
        }
    }

    public void setOnGameOver(Consumer<GameResult> handler) {
        this.onGameOver = handler;
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    public void newGame() {
        board.reset();
        gameOver = false;
        view.clearHighlights();
        updateView();
        updateTurnLabel();
        view.setEnabled(true);
        highlightCurrentPlayerPits();
    }

    public GameMode getMode() {
        return mode;
    }
}
