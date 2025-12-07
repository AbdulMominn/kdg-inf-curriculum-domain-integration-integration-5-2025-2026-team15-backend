package com.banditgames.platform.notifications.adapter.out;

import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.notifications.port.out.SaveNotificationPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventPublisher implements SaveNotificationPort {
    
    private final ApplicationEventPublisher applicationEventPublisher;
    
    public NotificationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
    
    @Override
    public Notification saveNotification(Notification notification) {
        notification.getUncommittedEvents().forEach(applicationEventPublisher::publishEvent);
        return notification;
    }
}
