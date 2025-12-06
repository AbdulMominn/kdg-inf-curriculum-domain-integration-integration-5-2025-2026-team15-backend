package com.banditgames.platform.lobby.domain;

import java.util.UUID;

public record MatchmakingRequestId(UUID id) {
    public MatchmakingRequestId() {
        this(UUID.randomUUID());
    }
    
    public static MatchmakingRequestId of(String id) {
        return new MatchmakingRequestId(UUID.fromString(id));
    }
}
