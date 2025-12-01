package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class MatchmakingRequestNotFoundException extends RuntimeException {
    public MatchmakingRequestNotFoundException(UUID requestId) {
        super("Matchmaking request not found: " + requestId);
    }
    
    public static MatchmakingRequestNotFoundException forPlayer(UUID playerId) {
        return new MatchmakingRequestNotFoundException(playerId);
    }
}