package com.banditgames.platform.notifications.domain;

import java.util.UUID;

public record NotificationId(UUID id) {
    public NotificationId() {
        this(UUID.randomUUID());
    }
}
