package com.ayo.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Board {
    public static final int TOTAL_PITS = 12;
    public static final int PITS_PER_PLAYER = 6;
    public static final int INITIAL_SEEDS = 4;

    private final int[] pits;
    private int humanScore;
    private int aiScore;
    private Player currentPlayer;

    public Board() {
        pits = new int[TOTAL_PITS];
        Arrays.fill(pits, INITIAL_SEEDS);
        humanScore = 0;
        aiScore = 0;
        currentPlayer = Player.HUMAN;
    }

    public void reset() {
        Arrays.fill(pits, INITIAL_SEEDS);
        humanScore = 0;
        aiScore = 0;
        currentPlayer = Player.HUMAN;
    }

    private Board(int[] pits, int humanScore, int aiScore, Player currentPlayer) {
        this.pits = Arrays.copyOf(pits, pits.length);
        this.humanScore = humanScore;
        this.aiScore = aiScore;
        this.currentPlayer = currentPlayer;
    }

    public Board copy() {
        return new Board(pits, humanScore, aiScore, currentPlayer);
    }

    public int[] getPits() {
        return Arrays.copyOf(pits, pits.length);
    }

    public int getSeeds(int pit) {
        return pits[pit];
    }

    public int getHumanScore() {
        return humanScore;
    }

    public int getAiScore() {
        return aiScore;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public List<Integer> getValidMoves() {
        List<Integer> moves = new ArrayList<>();
        for (int i = currentPlayer.getStartPit(); i <= currentPlayer.getEndPit(); i++) {
            if (pits[i] > 0) {
                moves.add(i);
            }
        }
        return moves;
    }

    public boolean isValidMove(int pit) {
        return currentPlayer.ownsPit(pit) && pits[pit] > 0;
    }

    public Move makeMove(int pit) {
        if (!isValidMove(pit)) {
            throw new IllegalArgumentException("Invalid move: pit " + pit);
        }

        int seeds = pits[pit];
        pits[pit] = 0;
        int currentPit = pit;

        // Sow seeds counter-clockwise
        while (seeds > 0) {
            currentPit = (currentPit + 1) % TOTAL_PITS;
            // Skip the starting pit if we go full circle
            if (currentPit == pit) {
                currentPit = (currentPit + 1) % TOTAL_PITS;
            }
            pits[currentPit]++;
            seeds--;
        }

        // Capture logic - if last seed lands in opponent's pit with 2 or 3 seeds
        int captured = captureSeeds(currentPit);

        // Switch player
        currentPlayer = currentPlayer.opponent();

        // Handle grand slam - if opponent has no seeds, give them back
        if (isOpponentStarved()) {
            returnCapturedSeeds(captured);
            captured = 0;
        }

        return new Move(pit, captured);
    }

    private int captureSeeds(int lastPit) {
        int captured = 0;
        Player opponent = currentPlayer.opponent();

        // Only capture from opponent's side
        if (!opponent.ownsPit(lastPit)) {
            return 0;
        }

        // Capture backwards while pits have 2 or 3 seeds
        int capturePit = lastPit;
        while (opponent.ownsPit(capturePit) && (pits[capturePit] == 2 || pits[capturePit] == 3)) {
            captured += pits[capturePit];
            pits[capturePit] = 0;
            capturePit = (capturePit - 1 + TOTAL_PITS) % TOTAL_PITS;
        }

        // Add to current player's score
        if (currentPlayer == Player.HUMAN) {
            humanScore += captured;
        } else {
            aiScore += captured;
        }

        return captured;
    }

    private boolean isOpponentStarved() {
        Player opponent = currentPlayer.opponent();
        for (int i = opponent.getStartPit(); i <= opponent.getEndPit(); i++) {
            if (pits[i] > 0) {
                return false;
            }
        }
        return true;
    }

    private void returnCapturedSeeds(int captured) {
        if (captured == 0) return;

        // Return seeds to current player's score and redistribute
        if (currentPlayer == Player.HUMAN) {
            humanScore -= captured;
        } else {
            aiScore -= captured;
        }
    }

    public boolean isGameOver() {
        // Game over if current player has no valid moves
        return getValidMoves().isEmpty();
    }

    public void collectRemainingSeeds() {
        // At game end, each player collects seeds on their side
        for (int i = Player.HUMAN.getStartPit(); i <= Player.HUMAN.getEndPit(); i++) {
            humanScore += pits[i];
            pits[i] = 0;
        }
        for (int i = Player.AI.getStartPit(); i <= Player.AI.getEndPit(); i++) {
            aiScore += pits[i];
            pits[i] = 0;
        }
    }

    public Player getWinner() {
        if (humanScore > aiScore) {
            return Player.HUMAN;
        } else if (aiScore > humanScore) {
            return Player.AI;
        }
        return null; // Draw
    }

    public int getScore(Player player) {
        return player == Player.HUMAN ? humanScore : aiScore;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("AI:   ");
        for (int i = 11; i >= 6; i--) {
            sb.append(String.format("%2d ", pits[i]));
        }
        sb.append(" [").append(aiScore).append("]\n");
        sb.append("Human:");
        for (int i = 0; i <= 5; i++) {
            sb.append(String.format("%2d ", pits[i]));
        }
        sb.append(" [").append(humanScore).append("]");
        return sb.toString();
    }
}
