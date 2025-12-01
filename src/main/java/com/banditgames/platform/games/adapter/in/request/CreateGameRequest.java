package com.banditgames.platform.games.adapter.in.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.Set;

public record CreateGameRequest(
    @NotBlank(message = "Game name is required")
    String name,
    
    String author,
    
    String rules,
    
    @NotBlank(message = "Description is required")
    String description,
    
    String thumbnailUrl,
    
    List<String> images,
    
    Set<String> tags,
    
    @Min(value = 1, message = "Estimated playtime must be at least 1 minute")
    int estimatedPlaytimeMinutes,
    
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