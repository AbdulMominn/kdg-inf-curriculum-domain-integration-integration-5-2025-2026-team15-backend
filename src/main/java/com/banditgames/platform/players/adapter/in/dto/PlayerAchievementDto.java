package com.banditgames.platform.players.adapter.in.dto;

import java.time.Instant;

public record PlayerAchievementDto(
    String id,
    String gameId,
    String achievementType,
    String achievementDescription,
    Instant unlockedAt
) {}