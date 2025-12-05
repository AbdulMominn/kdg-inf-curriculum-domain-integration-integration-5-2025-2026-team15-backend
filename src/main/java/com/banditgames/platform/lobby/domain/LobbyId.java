package com.banditgames.platform.lobby.domain;

import java.util.UUID;

public record LobbyId(UUID id) {
    public LobbyId() {
        this(UUID.randomUUID());
    }
    
    public static LobbyId of(String id) {
        return new LobbyId(UUID.fromString(id));
    }
}
