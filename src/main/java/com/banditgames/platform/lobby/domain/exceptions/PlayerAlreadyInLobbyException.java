package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class PlayerAlreadyInLobbyException extends RuntimeException {
    public PlayerAlreadyInLobbyException(UUID playerId) {
        super("Player is already in this lobby: " + playerId);
    }
}
