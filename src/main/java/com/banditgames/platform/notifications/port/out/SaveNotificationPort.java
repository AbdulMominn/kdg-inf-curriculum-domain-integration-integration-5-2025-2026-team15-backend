package com.banditgames.platform.notifications.port.out;

import com.banditgames.platform.notifications.domain.Notification;

public interface SaveNotificationPort {
    Notification saveNotification(Notification notification);
}
