package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.ToggleReadyCommand;
import com.banditgames.platform.lobby.port.in.ToggleReadyUseCase;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ToggleReadyUseCaseImpl implements ToggleReadyUseCase {
    
    private final LoadLobbyPort loadLobbyPort;
    private final List<SaveLobbyPort> saveLobbyPorts;
    
    public ToggleReadyUseCaseImpl(LoadLobbyPort loadLobbyPort, List<SaveLobbyPort> saveLobbyPorts) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPorts = saveLobbyPorts;
    }
    
    @Override
    public void toggleReady(ToggleReadyCommand command) {
        Lobby lobby = loadLobbyPort.loadLobby(command.lobbyId())
            .orElseThrow(() -> new LobbyNotFoundException(command.lobbyId().id()));
        
        lobby.togglePlayerReady(command.playerId());
        
        saveLobbyPorts.forEach(port -> port.saveLobby(lobby));
        
        lobby.commitEvents();
    }
}
