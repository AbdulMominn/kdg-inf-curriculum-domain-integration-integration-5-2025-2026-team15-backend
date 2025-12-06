package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class PlayerNotInLobbyException extends RuntimeException {
    public PlayerNotInLobbyException(UUID playerId) {
        super("Player is not in this lobby: " + playerId);
    }
}
