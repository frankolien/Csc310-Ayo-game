package com.ayo.model;

public record Move(int pit, int seedsCaptured) {
    public Move(int pit) {
        this(pit, 0);
    }
}
