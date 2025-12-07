package com.banditgames.platform.notifications.domain;

import com.banditgames.platform.common.events.DomainEvent;
import com.banditgames.platform.common.events.FriendRequestNotificationAcceptedEvent;
import com.banditgames.platform.common.events.LobbyInviteNotificationAcceptedEvent;
import com.banditgames.platform.players.domain.PlayerId;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Getter
public class Notification {
    private final NotificationId id;
    private final PlayerId recipientId;
    private final NotificationType type;
    private final String title;
    private final String message;
    private final PlayerId actorId;
    private final Map<String, Object> metadata;
    private final Instant createdAt;
    private final Instant expiresAt;
    private NotificationStatus status;
    private Instant deliveredAt;
    private Instant readAt;
    private Instant actionedAt;
    
    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();
    
    private Notification(NotificationId id, PlayerId recipientId, NotificationType type,
                        String title, String message, PlayerId actorId,
                        Map<String, Object> metadata, Instant expiresAt) {
        this.id = id;
        this.recipientId = recipientId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.actorId = actorId;
        this.metadata = metadata != null ? new HashMap<>(metadata) : new HashMap<>();
        this.createdAt = Instant.now();
        this.expiresAt = expiresAt;
        this.status = NotificationStatus.PENDING;
    }
    
    public static Notification create(PlayerId recipientId, NotificationType type,
                                     String title, String message, PlayerId actorId,
                                     Map<String, Object> metadata) {
        return create(recipientId, type, title, message, actorId, metadata, 7 * 24 * 60);
    }
    
    public static Notification create(PlayerId recipientId, NotificationType type,
                                     String title, String message, PlayerId actorId,
                                     Map<String, Object> metadata, int expirationMinutes) {
        if (recipientId == null) {
            throw new IllegalArgumentException("Recipient ID cannot be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("Notification type cannot be null");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        
        NotificationId id = new NotificationId();
        Instant expiresAt = expirationMinutes > 0 
            ? Instant.now().plusSeconds(expirationMinutes * 60L) 
            : null;
        
        return new Notification(id, recipientId, type, title, message, actorId, metadata, expiresAt);
    }

    public void markAsDelivered() {
        if (status != NotificationStatus.PENDING) {
            throw new IllegalStateException("Only pending notifications can be marked as delivered");
        }
        checkNotExpired();
        this.status = NotificationStatus.DELIVERED;
        this.deliveredAt = Instant.now();
    }

    public void markAsRead() {
        if (status == NotificationStatus.ACCEPTED || 
            status == NotificationStatus.REJECTED || 
            status == NotificationStatus.DISMISSED ||
            status == NotificationStatus.EXPIRED) {
            throw new IllegalStateException("Cannot mark actioned or expired notification as read");
        }
        checkNotExpired();
        this.status = NotificationStatus.READ;
        this.readAt = Instant.now();
    }

    public void accept(String displayName) {
        validateActionableNotification();
        if (type.getActionType() != NotificationActionType.ACCEPT_REJECT) {
            throw new IllegalStateException("Only ACCEPT_REJECT notifications can be accepted");
        }
        checkNotExpired();
        this.status = NotificationStatus.ACCEPTED;
        this.actionedAt = Instant.now();
        
        if (type == NotificationType.FRIEND_REQUEST && metadata.containsKey("friendshipId")) {
            UUID friendshipId = UUID.fromString(metadata.get("friendshipId").toString());
            this.uncommittedEvents.add(new FriendRequestNotificationAcceptedEvent(
                id.id(),
                friendshipId,
                recipientId.id()
            ));
        }
        
        if (type == NotificationType.LOBBY_INVITE && metadata.containsKey("lobbyId")) {
            UUID lobbyId = UUID.fromString(metadata.get("lobbyId").toString());
            this.uncommittedEvents.add(new LobbyInviteNotificationAcceptedEvent(
                id.id(),
                lobbyId,
                recipientId.id(),
                displayName
            ));
        }
    }

    public void reject() {
        validateActionableNotification();
        if (type.getActionType() != NotificationActionType.ACCEPT_REJECT) {
            throw new IllegalStateException("Only ACCEPT_REJECT notifications can be rejected");
        }
        checkNotExpired();
        this.status = NotificationStatus.REJECTED;
        this.actionedAt = Instant.now();
    }

    public void dismiss() {
        if (status == NotificationStatus.EXPIRED) {
            throw new IllegalStateException("Cannot dismiss expired notification");
        }
        if (type.getActionType() == NotificationActionType.ACCEPT_REJECT) {
            throw new IllegalStateException("ACCEPT_REJECT notifications must be accepted or rejected, not dismissed");
        }
        this.status = NotificationStatus.DISMISSED;
        this.actionedAt = Instant.now();
    }

    public void markAsExpired() {
        if (status == NotificationStatus.ACCEPTED || 
            status == NotificationStatus.REJECTED || 
            status == NotificationStatus.DISMISSED) {
            throw new IllegalStateException("Cannot expire notification that has been actioned");
        }
        this.status = NotificationStatus.EXPIRED;
    }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }
    
    public boolean requiresResponse() {
        return type.requiresResponse();
    }

    public boolean isActioned() {
        return status == NotificationStatus.ACCEPTED || 
               status == NotificationStatus.REJECTED || 
               status == NotificationStatus.DISMISSED;
    }
    
    private void validateActionableNotification() {
        if (status == NotificationStatus.ACCEPTED || 
            status == NotificationStatus.REJECTED || 
            status == NotificationStatus.DISMISSED) {
            throw new IllegalStateException("Notification has already been actioned");
        }
    }
    
    private void checkNotExpired() {
        if (isExpired()) {
            throw new IllegalStateException("Cannot perform action on expired notification");
        }
    }
    
    public Notification(NotificationId id, PlayerId recipientId, NotificationType type,
                       String title, String message, PlayerId actorId,
                       Map<String, Object> metadata, Instant createdAt, Instant expiresAt,
                       NotificationStatus status, Instant deliveredAt, Instant readAt,
                       Instant actionedAt) {
        this.id = id;
        this.recipientId = recipientId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.actorId = actorId;
        this.metadata = metadata != null ? new HashMap<>(metadata) : new HashMap<>();
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = status;
        this.deliveredAt = deliveredAt;
        this.readAt = readAt;
        this.actionedAt = actionedAt;
    }
    
    public List<DomainEvent> getUncommittedEvents() {
        return new ArrayList<>(uncommittedEvents);
    }
    
    public void commitEvents() {
        uncommittedEvents.clear();
    }
}
