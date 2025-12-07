package com.banditgames.platform.notifications.adapter.in.web.dto;

import com.banditgames.platform.notifications.domain.NotificationActionType;
import com.banditgames.platform.notifications.domain.NotificationStatus;
import com.banditgames.platform.notifications.domain.NotificationType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record NotificationDto(
    UUID id,
    UUID recipientId,
    NotificationType type,
    String title,
    String message,
    UUID actorId,
    Map<String, Object> metadata,
    Instant createdAt,
    Instant expiresAt,
    NotificationStatus status,
    Instant deliveredAt,
    Instant readAt,
    Instant actionedAt,
    NotificationActionType actionType,
    boolean requiresResponse
) {
}
