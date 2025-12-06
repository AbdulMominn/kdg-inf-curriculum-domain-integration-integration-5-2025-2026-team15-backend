package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class NotLobbyHostException extends RuntimeException {
    public NotLobbyHostException(UUID playerId, UUID lobbyId) {
        super("Player " + playerId + " is not the host of lobby " + lobbyId);
    }
}
