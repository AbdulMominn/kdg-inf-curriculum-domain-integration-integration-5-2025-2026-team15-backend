package com.banditgames.platform.games.adapter.in.dto;

import java.time.Instant;
import java.util.List;

public record GameDto(
    String id,
    String name,
    String description,
    String thumbnailUrl,
    String genre,
    List<AchievementDto> achievements,
    GameConfigurationDto configuration,
    boolean active,
    Instant createdAt,
    Instant updatedAt
) {}