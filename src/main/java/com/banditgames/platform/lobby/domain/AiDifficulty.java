package com.banditgames.platform.lobby.domain;

public enum AiDifficulty {
    EASY(1),
    MEDIUM(2),
    HARD(3);

    private final int level;

    AiDifficulty(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }
}