package com.banditgames.platform.lobby.domain.exceptions;

import java.util.UUID;

public class LobbyNotFoundException extends RuntimeException {
    public LobbyNotFoundException(UUID lobbyId) {
        super("Lobby not found: " + lobbyId);
    }
}
