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

@Service
@Transactional
public class CreateLobbyUseCaseImpl implements CreateLobbyUseCase {
    
    private final SaveLobbyPort saveLobbyPort;
    private final LoadGameMetadataPort loadGameMetadataPort;
    
    public CreateLobbyUseCaseImpl(SaveLobbyPort saveLobbyPort,
                                 LoadGameMetadataPort loadGameMetadataPort) {
        this.saveLobbyPort = saveLobbyPort;
        this.loadGameMetadataPort = loadGameMetadataPort;
    }
    
    @Override
    public LobbyId createLobby(CreateLobbyCommand command) {
        // Verify game exists and is active
        loadGameMetadataPort.loadGameMetadata(command.gameId())
            .filter(metadata -> metadata.isActive())
            .orElseThrow(() -> new IllegalArgumentException("Game not found or inactive"));
        
        LobbySettings settings;
        if (command.aiOpponentEnabled()) {
            settings = LobbySettings.withAiOpponent(command.maxPlayers(), command.aiDifficulty());
        } else if (command.isPublic()) {
            settings = LobbySettings.publicLobby(command.maxPlayers());
        } else {
            String passwordHash = command.password(); // TODO: Hash password properly
            settings = LobbySettings.privateLobby(passwordHash, command.maxPlayers());
        }
        
        Lobby lobby = Lobby.create(
            command.gameId(),
            command.hostPlayerId(),
            command.hostDisplayName(),
            settings,
            30 // Default expiration: 30 minutes
        );
        
        saveLobbyPort.saveLobby(lobby);
        
        return lobby.getId();
    }
}
