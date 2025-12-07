package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.JoinLobbyCommand;
import com.banditgames.platform.lobby.port.in.JoinLobbyUseCase;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class JoinLobbyUseCaseImpl implements JoinLobbyUseCase {
    
    private final LoadLobbyPort loadLobbyPort;
    private final List<SaveLobbyPort> saveLobbyPorts;
    
    public JoinLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort, List<SaveLobbyPort> saveLobbyPorts) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPorts = saveLobbyPorts;
    }
    
    @Override
    public void joinLobby(JoinLobbyCommand command) {
        Lobby lobby = loadLobbyPort.loadLobby(command.lobbyId())
            .orElseThrow(() -> new LobbyNotFoundException(command.lobbyId().id()));
        
        if (command.password() != null) {
            String hashedPassword = command.password(); // TODO: hash pw properly
            if (!lobby.getSettings().verifyPassword(hashedPassword)) {
                throw new IllegalArgumentException("Invalid password");
            }
        }
        
        lobby.addParticipant(command.playerId(), command.displayName(), null);
        
        saveLobbyPorts.forEach(port -> port.saveLobby(lobby));
        
        lobby.commitEvents();
    }
}
