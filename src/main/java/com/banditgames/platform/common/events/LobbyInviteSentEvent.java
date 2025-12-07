package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record LobbyInviteSentEvent(
    UUID uuid,
    EventCatalog eventCatalog,
    Instant eventPit,
    UUID lobbyId,
    UUID inviterId,
    UUID inviteeId
) implements DomainEvent {
    
    public LobbyInviteSentEvent(UUID lobbyId, UUID inviterId, UUID inviteeId) {
        this(
            UUID.randomUUID(),
            EventCatalog.LOBBY_INVITE_SENT,
            Instant.now(),
            lobbyId,
            inviterId,
            inviteeId
        );
    }
}
