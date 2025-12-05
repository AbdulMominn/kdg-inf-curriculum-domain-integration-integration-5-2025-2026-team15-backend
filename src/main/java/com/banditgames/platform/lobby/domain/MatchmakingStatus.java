package com.banditgames.platform.lobby.domain;

public enum MatchmakingStatus {
    PENDING,      // Actively searching for a match
    MATCHED,      // Found a match, lobby created
    CANCELLED,    // Player cancelled the request
    EXPIRED       // Request timed out without finding a match
}
