package com.banditgames.platform.players.adapter.in.dto;

import java.time.Instant;
import java.util.List;

public record PlayerDto(
    String id,
    String username,
    String displayName,
    String avatarUrl,
    String bio,
    String email,
    PlayerStatsDto stats,
    PlayerSettingsDto settings,
    List<PlayerAchievementDto> achievements,
    int totalAchievementPoints,
    Instant createdAt,
    Instant lastSeen
) {}