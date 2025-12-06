package com.banditgames.platform.players.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
public class Friendship {
    private UUID id;
    private UUID requesterId;
    private UUID recipientId;
    private FriendshipStatus status;
    private Instant createdAt;
    private Instant respondedAt;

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
        return new Friendship(requesterId, recipientId);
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
}