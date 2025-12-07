package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record FriendRequestNotificationAcceptedEvent(
    UUID uuid,
    EventCatalog eventCatalog,
    Instant eventPit,
    UUID notificationId,
    UUID friendshipId,
    UUID recipientId
) implements DomainEvent {
    
    public FriendRequestNotificationAcceptedEvent(UUID notificationId, UUID friendshipId, UUID recipientId) {
        this(
            UUID.randomUUID(),
            EventCatalog.FRIEND_REQUEST_NOTIFICATION_ACCEPTED,
            Instant.now(),
            notificationId,
            friendshipId,
            recipientId
        );
    }
}
