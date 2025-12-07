package com.banditgames.platform.notifications.port.in;

import com.banditgames.platform.notifications.domain.NotificationId;
import com.banditgames.platform.players.domain.PlayerId;

public record AcceptNotificationCommand(
    NotificationId notificationId,
    PlayerId playerId,
    String displayName
) {
}
