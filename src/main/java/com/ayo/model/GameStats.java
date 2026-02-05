package com.ayo.model;

import java.io.*;
import java.nio.file.*;

public class GameStats {
    private static final String STATS_FILE = System.getProperty("user.home") + "/.ayo-game/stats.dat";

    private int playerWinsVsAi = 0;
    private int aiWins = 0;
    private int drawsVsAi = 0;
    private int player1WinsLocal = 0;
    private int player2WinsLocal = 0;
    private int drawsLocal = 0;

    private static GameStats instance;

    private GameStats() {
        load();
    }

    public static GameStats getInstance() {
        if (instance == null) {
            instance = new GameStats();
        }
        return instance;
    }

    // VS AI stats
    public int getPlayerWinsVsAi() { return playerWinsVsAi; }
    public int getAiWins() { return aiWins; }
    public int getDrawsVsAi() { return drawsVsAi; }
    public int getTotalGamesVsAi() { return playerWinsVsAi + aiWins + drawsVsAi; }

    // Local multiplayer stats
    public int getPlayer1WinsLocal() { return player1WinsLocal; }
    public int getPlayer2WinsLocal() { return player2WinsLocal; }
    public int getDrawsLocal() { return drawsLocal; }
    public int getTotalGamesLocal() { return player1WinsLocal + player2WinsLocal + drawsLocal; }

    // Total stats
    public int getTotalGames() { return getTotalGamesVsAi() + getTotalGamesLocal(); }

    public void recordWinVsAi(boolean playerWon) {
        if (playerWon) {
            playerWinsVsAi++;
        } else {
            aiWins++;
        }
        save();
    }

    public void recordDrawVsAi() {
        drawsVsAi++;
        save();
    }

    public void recordLocalGameResult(int winner) {
        if (winner == 1) {
            player1WinsLocal++;
        } else if (winner == 2) {
            player2WinsLocal++;
        } else {
            drawsLocal++;
        }
        save();
    }

    public void resetStats() {
        playerWinsVsAi = 0;
        aiWins = 0;
        drawsVsAi = 0;
        player1WinsLocal = 0;
        player2WinsLocal = 0;
        drawsLocal = 0;
        save();
    }

    public void save() {
        try {
            Path path = Paths.get(STATS_FILE);
            Files.createDirectories(path.getParent());

            try (DataOutputStream out = new DataOutputStream(new FileOutputStream(STATS_FILE))) {
                out.writeInt(playerWinsVsAi);
                out.writeInt(aiWins);
                out.writeInt(drawsVsAi);
                out.writeInt(player1WinsLocal);
                out.writeInt(player2WinsLocal);
                out.writeInt(drawsLocal);
            }
        } catch (IOException e) {
            System.err.println("Failed to save stats: " + e.getMessage());
        }
    }

    public void load() {
        try {
            if (!Files.exists(Paths.get(STATS_FILE))) return;

            try (DataInputStream in = new DataInputStream(new FileInputStream(STATS_FILE))) {
                playerWinsVsAi = in.readInt();
                aiWins = in.readInt();
                drawsVsAi = in.readInt();
                player1WinsLocal = in.readInt();
                player2WinsLocal = in.readInt();
                drawsLocal = in.readInt();
            }
        } catch (IOException e) {
            System.err.println("Failed to load stats: " + e.getMessage());
        }
    }
}
