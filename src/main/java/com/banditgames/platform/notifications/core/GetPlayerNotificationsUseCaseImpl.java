package com.banditgames.platform.notifications.core;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.notifications.port.in.GetPlayerNotificationsUseCase;
import com.banditgames.platform.notifications.port.out.LoadNotificationPort;
import com.banditgames.platform.players.domain.PlayerId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetPlayerNotificationsUseCaseImpl implements GetPlayerNotificationsUseCase {
    
    private final LoadNotificationPort loadNotificationPort;
    
    public GetPlayerNotificationsUseCaseImpl(LoadNotificationPort loadNotificationPort) {
        this.loadNotificationPort = loadNotificationPort;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Notification> getPlayerNotifications(PlayerId playerId) {
        return loadNotificationPort.loadNotificationsByRecipient(playerId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Notification> getUnreadNotifications(PlayerId playerId) {
        return loadNotificationPort.loadUnreadNotifications(playerId);
    }
}
