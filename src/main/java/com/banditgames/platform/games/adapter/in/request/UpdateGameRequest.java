package com.banditgames.platform.games.adapter.in.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record UpdateGameRequest(
    @NotBlank(message = "Game name is required")
    String name,
    
    String author,
    
    String rules,
    
    @NotBlank(message = "Description is required")
    String description,
    
    String thumbnailUrl,
    
    @NotBlank(message = "Genre is required")
    String genre,
    
    @Min(value = 1, message = "Estimated playtime must be at least 1 minute")
    int estimatedPlaytimeMinutes
) {}