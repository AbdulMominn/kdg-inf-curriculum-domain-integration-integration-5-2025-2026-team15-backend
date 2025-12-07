package com.banditgames.platform.notifications.port.in;

import com.banditgames.platform.notifications.domain.NotificationId;

public interface SendNotificationUseCase {
    NotificationId sendNotification(SendNotificationCommand command);
}
