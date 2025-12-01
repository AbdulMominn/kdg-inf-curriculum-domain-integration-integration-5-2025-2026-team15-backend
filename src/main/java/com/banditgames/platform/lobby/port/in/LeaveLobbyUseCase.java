package com.banditgames.platform.lobby.port.in;

import java.util.UUID;

public interface LeaveLobbyUseCase {
    void leaveLobby(UUID lobbyId, UUID playerId);
}