package com.banditgames.platform.notifications.port.in;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.List;

public interface GetPlayerNotificationsUseCase {
    List<Notification> getPlayerNotifications(PlayerId playerId);
    List<Notification> getUnreadNotifications(PlayerId playerId);
}
