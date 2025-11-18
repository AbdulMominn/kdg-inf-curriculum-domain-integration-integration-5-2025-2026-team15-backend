package com.banditgames.platform.games.domain;

import java.util.UUID;

public record GameId(UUID id) {
    public GameId() {
        this(UUID.randomUUID());
    }
    
    public static GameId of(String id) {
        return new GameId(UUID.fromString(id));
    }
}