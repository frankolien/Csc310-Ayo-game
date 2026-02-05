package com.ayo.model;

public enum Player {
    HUMAN(0, 5),
    AI(6, 11);

    private final int startPit;
    private final int endPit;

    Player(int startPit, int endPit) {
        this.startPit = startPit;
        this.endPit = endPit;
    }

    public int getStartPit() {
        return startPit;
    }

    public int getEndPit() {
        return endPit;
    }

    public Player opponent() {
        return this == HUMAN ? AI : HUMAN;
    }

    public boolean ownsPit(int pit) {
        return pit >= startPit && pit <= endPit;
    }
}
