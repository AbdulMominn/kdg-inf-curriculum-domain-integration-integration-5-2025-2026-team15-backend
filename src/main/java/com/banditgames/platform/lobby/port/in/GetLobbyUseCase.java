package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;

public interface GetLobbyUseCase {
    Lobby getLobby(LobbyId lobbyId);
}
