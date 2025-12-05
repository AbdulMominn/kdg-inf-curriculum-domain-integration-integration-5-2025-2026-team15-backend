package com.banditgames.platform.common.events;

public enum EventCatalog {
    // Game events
    GAME_REGISTERED,
    GAME_UPDATED,
    GAME_DEACTIVATED,
    
    // Lobby events
    LOBBY_CREATED,
    PLAYER_JOINED_LOBBY,
    PLAYER_LEFT_LOBBY,
    PLAYER_READY_CHANGED,
    LOBBY_STARTED,
    LOBBY_CANCELLED,
    
    // Matchmaking events
    MATCHMAKING_REQUESTED,
    MATCHMAKING_MATCHED,
    MATCHMAKING_CANCELLED,
    
    // Achievement events
    ACHIEVEMENT_ACQUIRED
}
