package com.banditgames.platform.players.domain;

import com.banditgames.platform.common.events.DomainEvent;
import com.banditgames.platform.common.events.FriendRequestAcceptedEvent;
import com.banditgames.platform.common.events.FriendRequestSentEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class Friendship {
    private UUID id;
    private UUID requesterId;
    private UUID recipientId;
    private FriendshipStatus status;
    private Instant createdAt;
    private Instant respondedAt;
    
    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();

    private Friendship(UUID requesterId, UUID recipientId) {
        this.id = UUID.randomUUID();
        this.requesterId = requesterId;
        this.recipientId = recipientId;
        this.status = FriendshipStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public static Friendship request(UUID requesterId, UUID recipientId) {
        if (requesterId.equals(recipientId)) {
            throw new IllegalArgumentException("Cannot send friend request to yourself");
        }
        Friendship friendship = new Friendship(requesterId, recipientId);
        friendship.uncommittedEvents.add(new FriendRequestSentEvent(
            friendship.id,
            friendship.requesterId,
            friendship.recipientId
        ));
        return friendship;
    }

    public void accept(UUID acceptorId) {
        if (!acceptorId.equals(recipientId)) {
            throw new IllegalArgumentException("Only the recipient can accept the friend request");
        }
        if (status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Can only accept pending friend requests");
        }
        this.status = FriendshipStatus.ACCEPTED;
        this.respondedAt = Instant.now();
        
        this.uncommittedEvents.add(new FriendRequestAcceptedEvent(
            this.id,
            this.requesterId,
            this.recipientId
        ));
    }

    public void reject() {
        if (status != FriendshipStatus.PENDING) {
            throw new IllegalStateException("Can only reject pending friend requests");
        }
        this.status = FriendshipStatus.REJECTED;
        this.respondedAt = Instant.now();
    }

    public void block() {
        this.status = FriendshipStatus.BLOCKED;
        this.respondedAt = Instant.now();
    }

    public boolean isPending() {
        return status == FriendshipStatus.PENDING;
    }

    public boolean isAccepted() {
        return status == FriendshipStatus.ACCEPTED;
    }

    public boolean involvesPlayer(UUID playerId) {
        return requesterId.equals(playerId) || recipientId.equals(playerId);
    }
    
    public static Friendship fromPersistence(UUID id, UUID requesterId, UUID recipientId, 
                                            FriendshipStatus status, Instant createdAt, Instant respondedAt) {
        Friendship friendship = new Friendship(requesterId, recipientId);
        friendship.id = id;
        friendship.status = status;
        friendship.createdAt = createdAt;
        friendship.respondedAt = respondedAt;
        return friendship;
    }
    
    public List<DomainEvent> getUncommittedEvents() {
        return new ArrayList<>(uncommittedEvents);
    }
    
    public void commitEvents() {
        uncommittedEvents.clear();
    }
}