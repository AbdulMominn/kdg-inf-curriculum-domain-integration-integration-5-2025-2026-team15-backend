package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record AchievementAcquiredEvent(
    UUID gameId,
    UUID playerId,
    UUID achievementId,
    String achievementName,
    String achievementDescription,
    String achievementImageUrl,
    int points,
    Instant timestamp
) {
}