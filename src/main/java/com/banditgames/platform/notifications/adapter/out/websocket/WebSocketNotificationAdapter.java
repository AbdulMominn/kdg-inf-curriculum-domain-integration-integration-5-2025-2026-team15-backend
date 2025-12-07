package com.banditgames.platform.notifications.adapter.out.websocket;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.notifications.port.out.NotifyPlayerPort;
import com.banditgames.platform.players.domain.PlayerId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class WebSocketNotificationAdapter implements NotifyPlayerPort {
    
    private static final Logger log = LoggerFactory.getLogger(WebSocketNotificationAdapter.class);
    
    @Override
    public void notifyPlayer(PlayerId playerId, Notification notification) {
        log.info("Notifying player {} about notification {}", playerId.id(), notification.getId().id());
    }
}
