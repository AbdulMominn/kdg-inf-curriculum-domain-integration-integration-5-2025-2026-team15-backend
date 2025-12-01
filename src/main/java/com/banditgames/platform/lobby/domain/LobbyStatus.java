package com.banditgames.platform.lobby.domain;

public enum LobbyStatus {
    WAITING_FOR_PLAYERS,
    STARTING,
    IN_PROGRESS,
    COMPLETED,
    CANCELED;

    public boolean isActive() {
        return this == WAITING_FOR_PLAYERS || this == STARTING || this == IN_PROGRESS;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELED;
    }
}
