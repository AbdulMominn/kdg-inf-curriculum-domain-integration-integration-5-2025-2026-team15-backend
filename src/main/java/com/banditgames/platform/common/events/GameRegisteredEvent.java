package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record GameRegisteredEvent(
    UUID uuid,
    EventCatalog eventCatalog,
    Instant eventPit,
    UUID gameId,
    String gameName,
    String gameUrl,
    int minPlayers,
    int maxPlayers
) implements DomainEvent {
    
    public GameRegisteredEvent(UUID gameId, String gameName, String gameUrl, 
                              int minPlayers, int maxPlayers) {
        this(
            UUID.randomUUID(),
            EventCatalog.GAME_REGISTERED,
            Instant.now(),
            gameId,
            gameName,
            gameUrl,
            minPlayers,
            maxPlayers
        );
    }
}
