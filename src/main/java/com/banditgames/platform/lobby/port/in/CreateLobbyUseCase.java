package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.lobby.domain.LobbyId;

public interface CreateLobbyUseCase {
    LobbyId createLobby(CreateLobbyCommand command);
}