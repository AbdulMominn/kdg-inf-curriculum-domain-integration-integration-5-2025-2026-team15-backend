package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record FriendRequestAcceptedEvent(
    UUID uuid,
    EventCatalog eventCatalog,
    Instant eventPit,
    UUID friendshipId,
    UUID requesterId,
    UUID recipientId
) implements DomainEvent {
    
    public FriendRequestAcceptedEvent(UUID friendshipId, UUID requesterId, UUID recipientId) {
        this(
            UUID.randomUUID(),
            EventCatalog.FRIEND_REQUEST_ACCEPTED,
            Instant.now(),
            friendshipId,
            requesterId,
            recipientId
        );
    }
}
