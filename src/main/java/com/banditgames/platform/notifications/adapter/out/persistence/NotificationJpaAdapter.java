package com.banditgames.platform.notifications.adapter.out.persistence;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.notifications.domain.NotificationId;
import com.banditgames.platform.notifications.domain.NotificationStatus;
import com.banditgames.platform.notifications.port.out.LoadNotificationPort;
import com.banditgames.platform.notifications.port.out.SaveNotificationPort;
import com.banditgames.platform.players.domain.PlayerId;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class NotificationJpaAdapter implements LoadNotificationPort, SaveNotificationPort {
    
    private final NotificationJpaRepository notificationRepository;
    private final ObjectMapper objectMapper;
    
    public NotificationJpaAdapter(NotificationJpaRepository notificationRepository, ObjectMapper objectMapper) {
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
    }
    
    @Override
    public Optional<Notification> loadNotification(NotificationId notificationId) {
        return notificationRepository.findById(notificationId.id())
            .map(this::toDomain);
    }
    
    @Override
    public List<Notification> loadNotificationsByRecipient(PlayerId recipientId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId.id())
            .stream()
            .map(this::toDomain)
            .toList();
    }
    
    @Override
    public List<Notification> loadUnreadNotifications(PlayerId recipientId) {
        List<NotificationStatus> excludedStatuses = List.of(
            NotificationStatus.ACCEPTED,
            NotificationStatus.REJECTED,
            NotificationStatus.DISMISSED,
            NotificationStatus.EXPIRED
        );
        
        return notificationRepository.findUnreadByRecipientId(recipientId.id(), excludedStatuses)
            .stream()
            .map(this::toDomain)
            .toList();
    }
    
    @Override
    public Notification saveNotification(Notification notification) {
        NotificationJpaEntity entity = toEntity(notification);
        NotificationJpaEntity saved = notificationRepository.save(entity);
        return toDomain(saved);
    }
    
    private Notification toDomain(NotificationJpaEntity entity) {
        Map<String, Object> metadata = deserializeMetadata(entity.getMetadataJson());
        
        return new Notification(
            new NotificationId(entity.getId()),
            new PlayerId(entity.getRecipientId()),
            entity.getType(),
            entity.getTitle(),
            entity.getMessage(),
            entity.getActorId() != null ? new PlayerId(entity.getActorId()) : null,
            metadata,
            entity.getCreatedAt(),
            entity.getExpiresAt(),
            entity.getStatus(),
            entity.getDeliveredAt(),
            entity.getReadAt(),
            entity.getActionedAt()
        );
    }
    
    private NotificationJpaEntity toEntity(Notification notification) {
        NotificationJpaEntity entity = new NotificationJpaEntity();
        entity.setId(notification.getId().id());
        entity.setRecipientId(notification.getRecipientId().id());
        entity.setType(notification.getType());
        entity.setTitle(notification.getTitle());
        entity.setMessage(notification.getMessage());
        entity.setActorId(notification.getActorId() != null ? notification.getActorId().id() : null);
        entity.setMetadataJson(serializeMetadata(notification.getMetadata()));
        entity.setCreatedAt(notification.getCreatedAt());
        entity.setExpiresAt(notification.getExpiresAt());
        entity.setStatus(notification.getStatus());
        entity.setDeliveredAt(notification.getDeliveredAt());
        entity.setReadAt(notification.getReadAt());
        entity.setActionedAt(notification.getActionedAt());
        return entity;
    }
    
    private String serializeMetadata(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize metadata", e);
        }
    }
    
    private Map<String, Object> deserializeMetadata(String metadataJson) {
        if (metadataJson == null || metadataJson.isBlank()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(metadataJson, new TypeReference<Map<String, Object>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize metadata", e);
        }
    }
}
