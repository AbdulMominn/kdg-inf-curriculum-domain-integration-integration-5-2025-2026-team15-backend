package com.banditgames.platform.games.adapter.in.dto;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public record GameDto(
    String id,
    String name,
    String author,
    String rules,
    String description,
    String thumbnailUrl,
    List<String> images,
    Set<String> tags,
    int estimatedPlaytimeMinutes,
    String genre,
    List<AchievementDto> achievements,
    GameConfigurationDto configuration,
    boolean active,
    Instant createdAt,
    Instant updatedAt
) {}