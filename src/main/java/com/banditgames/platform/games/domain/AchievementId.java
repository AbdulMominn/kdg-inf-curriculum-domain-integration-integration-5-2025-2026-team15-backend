package com.banditgames.platform.games.domain;

import java.util.UUID;

public record AchievementId(UUID id) {
    public AchievementId() {
        this(UUID.randomUUID());
    }
    
    public static AchievementId of(String id) {
        return new AchievementId(UUID.fromString(id));
    }
}