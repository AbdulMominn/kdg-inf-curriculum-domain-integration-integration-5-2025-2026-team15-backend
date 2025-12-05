package com.banditgames.platform.lobby.domain.exceptions;

public class LobbyNotReadyException extends RuntimeException {
    public LobbyNotReadyException(String message) {
        super(message);
    }
}
