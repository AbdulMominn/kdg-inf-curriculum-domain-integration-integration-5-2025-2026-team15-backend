package com.banditgames.platform.lobby.domain;

public enum LobbyStatus {
    WAITING,      // Open for players to join
    READY,        // All players ready, can start game
    STARTING,     // Host initiated start, transitioning to game
    CANCELLED,    // Lobby was cancelled by host or system
    EXPIRED       // Lobby timed out without starting
}
