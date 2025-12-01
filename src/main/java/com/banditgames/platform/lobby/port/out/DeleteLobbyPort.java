package com.banditgames.platform.lobby.port.out;

import com.banditgames.platform.lobby.domain.LobbyId;

public interface DeleteLobbyPort {
    void deleteLobby(LobbyId lobbyId);
    
    int deleteExpiredLobbies();
}