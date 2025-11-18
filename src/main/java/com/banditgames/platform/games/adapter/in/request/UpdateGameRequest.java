package com.banditgames.platform.games.adapter.in.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateGameRequest(
    @NotBlank(message = "Game name is required")
    String name,
    
    @NotBlank(message = "Description is required")
    String description,
    
    String thumbnailUrl,
    
    @NotBlank(message = "Genre is required")
    String genre
) {}