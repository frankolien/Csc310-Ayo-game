package com.ayo.model;

import java.io.*;
import java.nio.file.*;

public class GameSettings {
    private static final String SETTINGS_FILE = System.getProperty("user.home") + "/.ayo-game/settings.dat";

    public enum Difficulty { EASY, MEDIUM, HARD }

    private String player1Name = "Player 1";
    private String player2Name = "Player 2";
    private Difficulty aiDifficulty = Difficulty.MEDIUM;
    private boolean soundEnabled = true;
    private boolean musicEnabled = true;

    private static GameSettings instance;

    private GameSettings() {
        load();
    }

    public static GameSettings getInstance() {
        if (instance == null) {
            instance = new GameSettings();
        }
        return instance;
    }

    public String getPlayer1Name() { return player1Name; }
    public void setPlayer1Name(String name) { this.player1Name = name; save(); }

    public String getPlayer2Name() { return player2Name; }
    public void setPlayer2Name(String name) { this.player2Name = name; save(); }

    public Difficulty getAiDifficulty() { return aiDifficulty; }
    public void setAiDifficulty(Difficulty difficulty) { this.aiDifficulty = difficulty; save(); }

    public boolean isSoundEnabled() { return soundEnabled; }
    public void setSoundEnabled(boolean enabled) { this.soundEnabled = enabled; save(); }

    public boolean isMusicEnabled() { return musicEnabled; }
    public void setMusicEnabled(boolean enabled) { this.musicEnabled = enabled; save(); }

    public int getAiDepth() {
        return switch (aiDifficulty) {
            case EASY -> 2;
            case MEDIUM -> 5;
            case HARD -> 8;
        };
    }

    public void save() {
        try {
            Path path = Paths.get(SETTINGS_FILE);
            Files.createDirectories(path.getParent());

            try (DataOutputStream out = new DataOutputStream(new FileOutputStream(SETTINGS_FILE))) {
                out.writeUTF(player1Name);
                out.writeUTF(player2Name);
                out.writeInt(aiDifficulty.ordinal());
                out.writeBoolean(soundEnabled);
                out.writeBoolean(musicEnabled);
            }
        } catch (IOException e) {
            System.err.println("Failed to save settings: " + e.getMessage());
        }
    }

    public void load() {
        try {
            if (!Files.exists(Paths.get(SETTINGS_FILE))) return;

            try (DataInputStream in = new DataInputStream(new FileInputStream(SETTINGS_FILE))) {
                player1Name = in.readUTF();
                player2Name = in.readUTF();
                aiDifficulty = Difficulty.values()[in.readInt()];
                soundEnabled = in.readBoolean();
                musicEnabled = in.readBoolean();
            }
        } catch (IOException e) {
            System.err.println("Failed to load settings: " + e.getMessage());
        }
    }
}
