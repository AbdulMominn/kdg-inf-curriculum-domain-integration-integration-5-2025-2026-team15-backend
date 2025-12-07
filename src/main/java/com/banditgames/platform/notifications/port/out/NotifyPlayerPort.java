package com.banditgames.platform.notifications.port.out;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.players.domain.PlayerId;

public interface NotifyPlayerPort {
    void notifyPlayer(PlayerId playerId, Notification notification);
}
