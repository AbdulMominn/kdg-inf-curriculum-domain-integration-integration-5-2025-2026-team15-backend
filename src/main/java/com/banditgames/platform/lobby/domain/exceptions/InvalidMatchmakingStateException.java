package com.banditgames.platform.lobby.domain.exceptions;

public class InvalidMatchmakingStateException extends RuntimeException {
    public InvalidMatchmakingStateException(String message) {
        super(message);
    }
}
