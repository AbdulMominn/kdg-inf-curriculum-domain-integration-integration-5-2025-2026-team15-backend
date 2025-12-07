package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record FriendRequestSentEvent(
    UUID uuid,
    EventCatalog eventCatalog,
    Instant eventPit,
    UUID friendshipId,
    UUID requesterId,
    UUID recipientId
) implements DomainEvent {
    
    public FriendRequestSentEvent(UUID friendshipId, UUID requesterId, UUID recipientId) {
        this(
            UUID.randomUUID(),
            EventCatalog.FRIEND_REQUEST_SENT,
            Instant.now(),
            friendshipId,
            requesterId,
            recipientId
        );
    }
}
