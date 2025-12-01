package com.banditgames.platform.lobby.port.in;

public interface HandleGameEndedUseCase {
    void handleGameEnded(HandleGameEndedCommand command);
}