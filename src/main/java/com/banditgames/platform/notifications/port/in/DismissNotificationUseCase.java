package com.banditgames.platform.notifications.port.in;

public interface DismissNotificationUseCase {
    void dismissNotification(DismissNotificationCommand command);
}
