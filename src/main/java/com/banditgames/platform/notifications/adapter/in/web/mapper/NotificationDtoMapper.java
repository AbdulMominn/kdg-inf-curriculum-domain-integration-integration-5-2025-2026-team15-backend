package com.banditgames.platform.notifications.adapter.in.web.mapper;

import com.banditgames.platform.notifications.adapter.in.web.dto.NotificationDto;
import com.banditgames.platform.notifications.domain.Notification;
import org.springframework.stereotype.Component;

@Component
public class NotificationDtoMapper {
    
    public NotificationDto toDto(Notification notification) {
        return new NotificationDto(
            notification.getId().id(),
            notification.getRecipientId().id(),
            notification.getType(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getActorId() != null ? notification.getActorId().id() : null,
            notification.getMetadata(),
            notification.getCreatedAt(),
            notification.getExpiresAt(),
            notification.getStatus(),
            notification.getDeliveredAt(),
            notification.getReadAt(),
            notification.getActionedAt(),
            notification.getType().getActionType(),
            notification.requiresResponse()
        );
    }
}
