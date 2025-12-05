package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record GameUpdatedEvent(
    UUID uuid,
    EventCatalog eventCatalog,
    Instant eventPit,
    UUID gameId,
    String gameName,
    String gameUrl,
    int minPlayers,
    int maxPlayers,
    boolean isActive
) implements DomainEvent {
    
    public GameUpdatedEvent(UUID gameId, String gameName, String gameUrl,
                           int minPlayers, int maxPlayers, boolean isActive) {
        this(
            UUID.randomUUID(),
            EventCatalog.GAME_UPDATED,
            Instant.now(),
            gameId,
            gameName,
            gameUrl,
            minPlayers,
            maxPlayers,
            isActive
        );
    }
}
