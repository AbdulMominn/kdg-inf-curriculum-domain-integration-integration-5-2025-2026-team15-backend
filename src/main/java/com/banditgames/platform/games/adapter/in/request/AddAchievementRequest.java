package com.banditgames.platform.games.adapter.in.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AddAchievementRequest(
    @NotBlank(message = "Achievement name is required")
    String achievementName,
    
    @NotBlank(message = "Achievement description is required")
    String achievementDescription,
    
    String imageUrl,
    
    @Min(value = 0, message = "Points must be at least 0")
    int points
) {}