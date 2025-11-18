package com.banditgames.platform.games.adapter.in.dto;

public record AchievementDto(
    String id,
    String achievementName,
    String achievementDescription,
    String imageUrl,
    int points
) {}