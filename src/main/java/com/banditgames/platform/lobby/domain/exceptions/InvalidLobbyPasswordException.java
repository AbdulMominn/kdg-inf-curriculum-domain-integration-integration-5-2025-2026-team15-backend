package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class InvalidLobbyPasswordException extends RuntimeException {
    public InvalidLobbyPasswordException(UUID lobbyId) {
        super("Invalid password for lobby: " + lobbyId);
    }
}