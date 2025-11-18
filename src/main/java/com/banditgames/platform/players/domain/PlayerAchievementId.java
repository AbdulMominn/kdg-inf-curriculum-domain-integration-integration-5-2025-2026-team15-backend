package com.banditgames.platform.players.domain;

import java.util.UUID;

public record PlayerAchievementId(UUID id) {
    public PlayerAchievementId() {
        this(UUID.randomUUID());
    }
    
    public static PlayerAchievementId of(String id) {
        return new PlayerAchievementId(UUID.fromString(id));
    }
}