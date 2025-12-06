package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.GameMetadata;
import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.banditgames.platform.lobby.port.in.StartGameCommand;
import com.banditgames.platform.lobby.port.in.StartGameResponse;
import com.banditgames.platform.lobby.port.in.StartGameUseCase;
import com.banditgames.platform.lobby.port.out.GameServicePort;
import com.banditgames.platform.lobby.port.out.LoadGameMetadataPort;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import com.banditgames.platform.players.domain.PlayerId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class StartGameUseCaseImpl implements StartGameUseCase {
    
    private final LoadLobbyPort loadLobbyPort;
    private final SaveLobbyPort saveLobbyPort;
    private final LoadGameMetadataPort loadGameMetadataPort;
    private final GameServicePort gameServicePort;
    
    public StartGameUseCaseImpl(
            LoadLobbyPort loadLobbyPort,
            SaveLobbyPort saveLobbyPort,
            LoadGameMetadataPort loadGameMetadataPort,
            GameServicePort gameServicePort) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPort = saveLobbyPort;
        this.loadGameMetadataPort = loadGameMetadataPort;
        this.gameServicePort = gameServicePort;
    }
    
    @Override
    @Transactional
    public StartGameResponse startGame(StartGameCommand command) {
        Lobby lobby = loadLobbyPort.loadLobby(command.lobbyId())
            .orElseThrow(() -> new IllegalArgumentException("Lobby not found"));
        
        GameMetadata gameMetadata = loadGameMetadataPort.loadGameMetadata(lobby.getGameId())
            .orElseThrow(() -> new IllegalStateException("Game metadata not found"));
        
        lobby.startGame(command.requesterId());
        
        String sessionId = UUID.randomUUID().toString();
        
        String gameServiceUrl = extractBaseUrl(gameMetadata.getGameUrlTemplate());
        String createdSessionId = gameServicePort.createGameSession(
            gameServiceUrl,
            sessionId,
            lobby.getParticipants(),
            gameMetadata.getPlayerFieldMappingStrategy()
        );
        
        lobby.setGameSessionId(createdSessionId);
        saveLobbyPort.saveLobby(lobby);
        
        String gameUrl = gameMetadata.buildGameUrl(createdSessionId);
        
        return new StartGameResponse(createdSessionId, gameUrl);
    }
    
    private String extractBaseUrl(String gameUrlTemplate) {
        int pathStart = gameUrlTemplate.indexOf('/', gameUrlTemplate.indexOf("://") + 3);
        if (pathStart > 0) {
            return gameUrlTemplate.substring(0, pathStart);
        }
        return gameUrlTemplate;
    }
}
