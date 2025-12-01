package com.banditgames.platform.lobby.port.out;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.LobbyStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadLobbyPort {
    Optional<Lobby> loadLobby(LobbyId lobbyId);
    
    Optional<Lobby> loadLobbyByExternalGameId(String externalGameId);
    
    List<Lobby> loadLobbiesByGame(UUID gameId);
    
    List<Lobby> loadPublicLobbiesByGame(UUID gameId);
    
    List<Lobby> loadLobbiesByStatus(LobbyStatus status);
    
    Optional<Lobby> loadPlayerActiveLobby(UUID playerId);
    
    List<Lobby> loadPlayerLobbyHistory(UUID playerId);
    
    boolean isPlayerInAnyActiveLobby(UUID playerId);
}