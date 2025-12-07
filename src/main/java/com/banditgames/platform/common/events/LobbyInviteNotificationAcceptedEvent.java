package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record LobbyInviteNotificationAcceptedEvent(
    UUID uuid,
    EventCatalog eventCatalog,
    Instant eventPit,
    UUID notificationId,
    UUID lobbyId,
    UUID inviteeId,
    String inviteeDisplayName
) implements DomainEvent {
    
    public LobbyInviteNotificationAcceptedEvent(UUID notificationId, UUID lobbyId, UUID inviteeId, String inviteeDisplayName) {
        this(
            UUID.randomUUID(),
            EventCatalog.LOBBY_INVITE_NOTIFICATION_ACCEPTED,
            Instant.now(),
            notificationId,
            lobbyId,
            inviteeId,
            inviteeDisplayName
        );
    }
}
