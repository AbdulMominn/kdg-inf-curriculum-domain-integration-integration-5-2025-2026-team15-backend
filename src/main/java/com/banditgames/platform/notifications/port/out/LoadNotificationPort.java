package com.banditgames.platform.notifications.port.out;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.notifications.domain.NotificationId;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.List;
import java.util.Optional;

public interface LoadNotificationPort {
    Optional<Notification> loadNotification(NotificationId notificationId);
    List<Notification> loadNotificationsByRecipient(PlayerId recipientId);
    List<Notification> loadUnreadNotifications(PlayerId recipientId);
}
