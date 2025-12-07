package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.InviteToLobbyCommand;
import com.banditgames.platform.lobby.port.in.InviteToLobbyUseCase;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InviteToLobbyUseCaseImpl implements InviteToLobbyUseCase {
    
    private final LoadLobbyPort loadLobbyPort;
    private final List<SaveLobbyPort> saveLobbyPorts;
    
    public InviteToLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort, List<SaveLobbyPort> saveLobbyPorts) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPorts = saveLobbyPorts;
    }
    
    @Override
    public void inviteToLobby(InviteToLobbyCommand command) {
        Lobby lobby = loadLobbyPort.loadLobby(command.lobbyId())
            .orElseThrow(() -> new LobbyNotFoundException(command.lobbyId().id()));
        
        lobby.invitePlayer(command.inviterId(), command.inviteeId());
        
        saveLobbyPorts.forEach(port -> port.saveLobby(lobby));
        
        lobby.commitEvents();
    }
}
