package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.LeaveLobbyCommand;
import com.banditgames.platform.lobby.port.in.LeaveLobbyUseCase;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LeaveLobbyUseCaseImpl implements LeaveLobbyUseCase {
    
    private final LoadLobbyPort loadLobbyPort;
    private final List<SaveLobbyPort> saveLobbyPorts;
    
    public LeaveLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort, List<SaveLobbyPort> saveLobbyPorts) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPorts = saveLobbyPorts;
    }
    
    @Override
    public void leaveLobby(LeaveLobbyCommand command) {
        Lobby lobby = loadLobbyPort.loadLobby(command.lobbyId())
            .orElseThrow(() -> new LobbyNotFoundException(command.lobbyId().id()));
        
        lobby.removeParticipant(command.playerId());
        
        saveLobbyPorts.forEach(port -> port.saveLobby(lobby));
        
        lobby.commitEvents();
    }
}
