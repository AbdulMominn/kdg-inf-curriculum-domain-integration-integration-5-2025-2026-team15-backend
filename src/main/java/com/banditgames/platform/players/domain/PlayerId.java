package com.banditgames.platform.players.domain;

import java.util.UUID;

public record PlayerId(UUID id) {
    public PlayerId() {
        this(UUID.randomUUID());
    }
    
    public static PlayerId of(String id) {
        return new PlayerId(UUID.fromString(id));
    }
}