package com.ayo.ai;

import com.ayo.model.Board;
import javafx.concurrent.Task;

/**
 * JavaFX Task that runs AI computation on a background thread.
 * This prevents the UI from freezing while the AI calculates its move.
 *
 * Usage:
 *   AITask task = new AITask(board);
 *   task.setOnSucceeded(e -> {
 *       int bestMove = task.getValue();
 *       // Update UI with the move
 *   });
 *   executorService.submit(task);
 */
public class AITask extends Task<Integer> {
    private final Board board;
    private final AIPlayer aiPlayer;

    public AITask(Board board) {
        this.board = board.copy(); // Work on a copy to avoid race conditions
        this.aiPlayer = new AIPlayer();
    }

    public AITask(Board board, int depth) {
        this.board = board.copy();
        this.aiPlayer = new AIPlayer(depth);
    }

    @Override
    protected Integer call() throws Exception {
        // This runs on a background thread
        updateMessage("AI is thinking...");

        // Simulate some thinking time for visual feedback (optional)
        Thread.sleep(300);

        // Compute the best move using Minimax
        int bestMove = aiPlayer.findBestMove(board);

        updateMessage("AI selected pit " + bestMove);
        return bestMove;
    }
}
