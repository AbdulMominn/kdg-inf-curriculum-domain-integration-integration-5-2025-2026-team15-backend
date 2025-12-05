package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.GetLobbyUseCase;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetLobbyUseCaseImpl implements GetLobbyUseCase {
    
    private final LoadLobbyPort loadLobbyPort;
    
    public GetLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort) {
        this.loadLobbyPort = loadLobbyPort;
    }
    
    @Override
    public Lobby getLobby(LobbyId lobbyId) {
        return loadLobbyPort.loadLobby(lobbyId)
            .orElseThrow(() -> new LobbyNotFoundException(lobbyId.id()));
    }
}
