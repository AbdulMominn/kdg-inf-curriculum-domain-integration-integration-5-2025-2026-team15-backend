package com.banditgames.platform.games.adapter.in.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateGameRequest(
    @NotBlank(message = "Game name is required")
    String name,
    
    @NotBlank(message = "Description is required")
    String description,
    
    String thumbnailUrl,
    
    @NotBlank(message = "Genre is required")
    String genre,
    
    @NotBlank(message = "Game URL is required")
    String gameUrl,
    
    @Min(value = 1, message = "Minimum players must be at least 1")
    int minPlayers,
    
    @Min(value = 1, message = "Maximum players must be at least 1")
    int maxPlayers,
    
    @Min(value = 1, message = "Estimated play time must be at least 1 minute")
    int estimatedPlayTime
) {}