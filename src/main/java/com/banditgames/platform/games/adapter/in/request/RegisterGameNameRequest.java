package com.banditgames.platform.games.adapter.in.request;

import jakarta.validation.constraints.NotBlank;

public record RegisterGameNameRequest(
    @NotBlank(message = "Game name is required")
    String name,
    
    String backendUrl,
    
    @NotBlank(message = "Game genre is required")
    String genre
) {
}
