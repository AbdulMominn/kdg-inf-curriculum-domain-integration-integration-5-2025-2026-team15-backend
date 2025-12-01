package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class PlayerAlreadyInLobbyException extends RuntimeException {
    public PlayerAlreadyInLobbyException(UUID playerId, UUID lobbyId) {
        super("Player " + playerId + " is already in lobby " + lobbyId);
    }
    
    public PlayerAlreadyInLobbyException(UUID playerId) {
        super("Player " + playerId + " is already in another lobby");
    }
}