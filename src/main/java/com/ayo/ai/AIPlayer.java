package com.ayo.ai;

import com.ayo.model.Board;
import com.ayo.model.Player;

import java.util.List;

public class AIPlayer {
    private static final int DEFAULT_DEPTH = 6;
    private final int maxDepth;

    public AIPlayer() {
        this(DEFAULT_DEPTH);
    }

    public AIPlayer(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    public int findBestMove(Board board) {
        List<Integer> validMoves = board.getValidMoves();
        if (validMoves.isEmpty()) {
            return -1;
        }

        int bestMove = validMoves.get(0);
        int bestValue = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (int move : validMoves) {
            Board copy = board.copy();
            copy.makeMove(move);
            int value = minimax(copy, maxDepth - 1, alpha, beta, false);

            if (value > bestValue) {
                bestValue = value;
                bestMove = move;
            }
            alpha = Math.max(alpha, value);
        }

        return bestMove;
    }

    private int minimax(Board board, int depth, int alpha, int beta, boolean maximizing) {
        if (depth == 0 || board.isGameOver()) {
            return evaluate(board);
        }

        List<Integer> validMoves = board.getValidMoves();

        if (maximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (int move : validMoves) {
                Board copy = board.copy();
                copy.makeMove(move);
                int eval = minimax(copy, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) {
                    break; // Beta cutoff
                }
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (int move : validMoves) {
                Board copy = board.copy();
                copy.makeMove(move);
                int eval = minimax(copy, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) {
                    break; // Alpha cutoff
                }
            }
            return minEval;
        }
    }

    private int evaluate(Board board) {
        // Primary: score difference
        int scoreDiff = board.getAiScore() - board.getHumanScore();

        // Secondary: seed control (seeds on AI's side vs human's side)
        int aiSeeds = 0;
        int humanSeeds = 0;
        int[] pits = board.getPits();

        for (int i = Player.HUMAN.getStartPit(); i <= Player.HUMAN.getEndPit(); i++) {
            humanSeeds += pits[i];
        }
        for (int i = Player.AI.getStartPit(); i <= Player.AI.getEndPit(); i++) {
            aiSeeds += pits[i];
        }

        int seedControl = aiSeeds - humanSeeds;

        // Tertiary: mobility (number of valid moves)
        int mobility = 0;
        if (board.getCurrentPlayer() == Player.AI) {
            mobility = board.getValidMoves().size();
        }

        // Weighted evaluation
        return scoreDiff * 10 + seedControl + mobility;
    }
}
