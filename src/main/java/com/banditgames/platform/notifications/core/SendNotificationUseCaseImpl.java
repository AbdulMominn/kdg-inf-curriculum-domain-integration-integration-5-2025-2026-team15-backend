package com.banditgames.platform.notifications.core;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.notifications.domain.NotificationId;
import com.banditgames.platform.notifications.port.in.SendNotificationCommand;
import com.banditgames.platform.notifications.port.in.SendNotificationUseCase;
import com.banditgames.platform.notifications.port.out.NotifyPlayerPort;
import com.banditgames.platform.notifications.port.out.SaveNotificationPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SendNotificationUseCaseImpl implements SendNotificationUseCase {
    
    private final List<SaveNotificationPort> saveNotificationPorts;
    private final NotifyPlayerPort notifyPlayerPort;
    
    public SendNotificationUseCaseImpl(List<SaveNotificationPort> saveNotificationPorts,
                                      NotifyPlayerPort notifyPlayerPort) {
        this.saveNotificationPorts = saveNotificationPorts;
        this.notifyPlayerPort = notifyPlayerPort;
    }
    
    @Override
    @Transactional
    public NotificationId sendNotification(SendNotificationCommand command) {
        Notification notification = Notification.create(
            command.recipientId(),
            command.type(),
            command.title(),
            command.message(),
            command.actorId(),
            command.metadata(),
            command.expirationMinutes()
        );
        
        saveNotificationPorts.forEach(port -> port.saveNotification(notification));
        
        notification.markAsDelivered();
        saveNotificationPorts.forEach(port -> port.saveNotification(notification));
        
        notifyPlayerPort.notifyPlayer(command.recipientId(), notification);
        
        return notification.getId();
    }
}
