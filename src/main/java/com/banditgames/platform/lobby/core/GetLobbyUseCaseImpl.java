package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.port.in.GetLobbyUseCase;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetLobbyUseCaseImpl implements GetLobbyUseCase {

    private final LoadLobbyPort loadLobbyPort;

    public GetLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort) {
        this.loadLobbyPort = loadLobbyPort;
    }

    @Override
    public Optional<Lobby> getLobby(UUID lobbyId) {
        return loadLobbyPort.loadLobby(LobbyId.of(lobbyId));
    }

    @Override
    public List<Lobby> getPublicLobbiesForGame(UUID gameId) {
        return loadLobbyPort.loadPublicLobbiesByGame(gameId);
    }

    @Override
    public Optional<Lobby> getPlayerCurrentLobby(UUID playerId) {
        return loadLobbyPort.loadPlayerActiveLobby(playerId);
    }

    @Override
    public List<Lobby> getPlayerLobbyHistory(UUID playerId) {
        return loadLobbyPort.loadPlayerLobbyHistory(playerId);
    }
}