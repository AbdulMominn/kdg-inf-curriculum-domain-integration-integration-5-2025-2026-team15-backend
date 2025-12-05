package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public record AchievementAcquiredEvent(
    UUID gameId,
    UUID playerId,
    String playerName,
    String achievementType,
    String achievementDescription,
    String messageType,
    Instant timestamp
) {}