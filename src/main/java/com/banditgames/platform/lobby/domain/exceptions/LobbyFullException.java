package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class LobbyFullException extends RuntimeException {
    public LobbyFullException(UUID lobbyId) {
        super("Lobby is full: " + lobbyId);
    }
}
