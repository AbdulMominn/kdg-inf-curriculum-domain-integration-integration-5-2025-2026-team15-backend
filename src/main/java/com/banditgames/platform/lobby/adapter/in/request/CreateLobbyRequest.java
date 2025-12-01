package com.banditgames.platform.lobby.adapter.in.request;

import com.banditgames.platform.lobby.domain.AiDifficulty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateLobbyRequest(
    @NotNull(message = "Game ID is required")
    UUID gameId,
    
    @Min(value = 2, message = "Minimum 2 players required")
    @Max(value = 10, message = "Maximum 10 players allowed")
    int maxPlayers,
    
    boolean isPublic,
    
    String password,
    
    boolean allowSpectators,
    
    boolean useAiOpponent,
    
    AiDifficulty aiDifficulty
) {
    public CreateLobbyRequest {
        if (maxPlayers == 0) {
            maxPlayers = 2;
        }
    }
}