package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.lobby.domain.Lobby;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetLobbyUseCase {
    Optional<Lobby> getLobby(UUID lobbyId);
    List<Lobby> getPublicLobbiesForGame(UUID gameId);
    Optional<Lobby> getPlayerCurrentLobby(UUID playerId);
    List<Lobby> getPlayerLobbyHistory(UUID playerId);
}