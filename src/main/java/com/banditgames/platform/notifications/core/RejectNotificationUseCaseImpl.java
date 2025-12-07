package com.banditgames.platform.notifications.core;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.notifications.port.in.RejectNotificationCommand;
import com.banditgames.platform.notifications.port.in.RejectNotificationUseCase;
import com.banditgames.platform.notifications.port.out.LoadNotificationPort;
import com.banditgames.platform.notifications.port.out.SaveNotificationPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RejectNotificationUseCaseImpl implements RejectNotificationUseCase {
    
    private final LoadNotificationPort loadNotificationPort;
    private final List<SaveNotificationPort> saveNotificationPorts;
    
    public RejectNotificationUseCaseImpl(LoadNotificationPort loadNotificationPort,
                                        List<SaveNotificationPort> saveNotificationPorts) {
        this.loadNotificationPort = loadNotificationPort;
        this.saveNotificationPorts = saveNotificationPorts;
    }
    
    @Override
    @Transactional
    public void rejectNotification(RejectNotificationCommand command) {
        Notification notification = loadNotificationPort.loadNotification(command.notificationId())
            .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        
        if (!notification.getRecipientId().equals(command.playerId())) {
            throw new IllegalArgumentException("Player is not the recipient of this notification");
        }
        
        notification.reject();
        saveNotificationPorts.forEach(port -> port.saveNotification(notification));
    }
}
