package com.banditgames.platform.players.adapter.in.messaging;

import java.time.Instant;
import java.util.UUID;

public record AchievementAcquiredMessage(
    UUID gameId,
    UUID playerId,
    String playerName,
    String achievementType,
    String achievementDescription,
    String messageType,
    Instant timestamp
) {}