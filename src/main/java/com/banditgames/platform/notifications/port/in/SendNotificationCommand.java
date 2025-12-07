package com.banditgames.platform.notifications.port.in;

import com.banditgames.platform.notifications.domain.NotificationType;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.Map;

public record SendNotificationCommand(
    PlayerId recipientId,
    NotificationType type,
    String title,
    String message,
    PlayerId actorId,
    Map<String, Object> metadata,
    int expirationMinutes
) {
    public SendNotificationCommand(PlayerId recipientId, NotificationType type,
                                  String title, String message, PlayerId actorId,
                                  Map<String, Object> metadata) {
        this(recipientId, type, title, message, actorId, metadata, 7 * 24 * 60);
    }
}
