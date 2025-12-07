package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.LobbySettings;
import com.banditgames.platform.lobby.port.in.CreateLobbyCommand;
import com.banditgames.platform.lobby.port.in.CreateLobbyUseCase;
import com.banditgames.platform.lobby.port.out.LoadGameMetadataPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CreateLobbyUseCaseImpl implements CreateLobbyUseCase {
    
    private final List<SaveLobbyPort> saveLobbyPorts;
    private final LoadGameMetadataPort loadGameMetadataPort;
    
    public CreateLobbyUseCaseImpl(List<SaveLobbyPort> saveLobbyPorts,
                                 LoadGameMetadataPort loadGameMetadataPort) {
        this.saveLobbyPorts = saveLobbyPorts;
        this.loadGameMetadataPort = loadGameMetadataPort;
    }
    
    @Override
    public LobbyId createLobby(CreateLobbyCommand command) {
        loadGameMetadataPort.loadGameMetadata(command.gameId())
            .filter(metadata -> metadata.isActive())
            .orElseThrow(() -> new IllegalArgumentException("Game not found or inactive"));
        
        LobbySettings settings;
        if (command.aiOpponentEnabled()) {
            settings = LobbySettings.withAiOpponent(command.maxPlayers(), command.aiDifficulty());
        } else if (command.isPublic()) {
            settings = LobbySettings.publicLobby(command.maxPlayers());
        } else {
            String passwordHash = command.password(); // TODO: should use an actual hashing function her
            settings = LobbySettings.privateLobby(passwordHash, command.maxPlayers());
        }
        
        Lobby lobby = Lobby.create(
            command.gameId(),
            command.hostPlayerId(),
            command.hostDisplayName(),
            settings,
            30
        );
        
        saveLobbyPorts.forEach(port -> port.saveLobby(lobby));
        
        lobby.commitEvents();
        
        return lobby.getId();
    }
}
