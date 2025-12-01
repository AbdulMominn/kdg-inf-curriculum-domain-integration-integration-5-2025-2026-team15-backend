package com.banditgames.platform.lobby.adapter.in.request;

import com.banditgames.platform.players.domain.SkillLevel;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record StartMatchmakingRequest(
    @NotNull(message = "Game ID is required")
    UUID gameId,
    
    SkillLevel preferredSkillLevel
) {
    public StartMatchmakingRequest {
        if (preferredSkillLevel == null) {
            preferredSkillLevel = SkillLevel.INTERMEDIATE;
        }
    }
}