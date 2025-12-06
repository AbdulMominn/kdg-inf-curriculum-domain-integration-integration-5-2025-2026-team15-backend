package com.banditgames.platform.lobby.domain.exceptions;

public class InvalidLobbyStateException extends RuntimeException {
    public InvalidLobbyStateException(String message) {
        super(message);
    }
}
