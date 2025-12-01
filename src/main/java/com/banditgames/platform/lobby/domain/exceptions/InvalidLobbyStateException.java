package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class InvalidLobbyStateException extends RuntimeException {
    public InvalidLobbyStateException(UUID lobbyId, String reason) {
        super("Invalid lobby state for lobby " + lobbyId + ": " + reason);
    }
}