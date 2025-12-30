package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.adapter.out.TicTacToeGameStartPublisher;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class StartGameUseCaseImpl implements StartGameUseCase {
    
    private final LoadLobbyPort loadLobbyPort;
    private final List<SaveLobbyPort> saveLobbyPorts;
    private final LoadGameMetadataPort loadGameMetadataPort;
    private final GameServicePort gameServicePort;
    private final TicTacToeGameStartPublisher ticTacToeGameStartPublisher;
    
    public StartGameUseCaseImpl(
            LoadLobbyPort loadLobbyPort,
            List<SaveLobbyPort> saveLobbyPorts,
            LoadGameMetadataPort loadGameMetadataPort,
            GameServicePort gameServicePort,
            TicTacToeGameStartPublisher ticTacToeGameStartPublisher) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPorts = saveLobbyPorts;
        this.loadGameMetadataPort = loadGameMetadataPort;
        this.gameServicePort = gameServicePort;
        this.ticTacToeGameStartPublisher = ticTacToeGameStartPublisher;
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
        
        // Check if this is a Tic-Tac-Toe game that should use RabbitMQ integration
        boolean isTicTacToeGame = gameMetadata.getGameName().equalsIgnoreCase("Tic-Tac-Toe") 
            || gameMetadata.getGameName().equalsIgnoreCase("TicTacToe");
        
        if (isTicTacToeGame) {
            // For Tic-Tac-Toe, assign player marks (X/O) based on join order before saving
            List<LobbyParticipant> participants = lobby.getParticipants();
            if (participants.size() >= 1) {
                participants.get(0).setTeamAssignment("X");
            }
            if (participants.size() >= 2) {
                participants.get(1).setTeamAssignment("O");
            }

            // Set session id and persist lobby so team assignments are saved
            lobby.setGameSessionId(sessionId);
            saveLobbyPorts.forEach(port -> port.saveLobby(lobby));
            
            // Publish to RabbitMQ - Tic-Tac-Toe service will respond with game.started
            ticTacToeGameStartPublisher.publishGameStart(lobby, sessionId);
            
            lobby.commitEvents();
            
            // Return response without URL - URLs will be set when game.started event arrives
            return new StartGameResponse(sessionId, null);
        } else {
            // For other games, use the existing HTTP-based flow
            String gameServiceUrl = extractBaseUrl(gameMetadata.getGameUrlTemplate());
            String createdSessionId = gameServicePort.createGameSession(
                gameServiceUrl,
                sessionId,
                lobby.getParticipants(),
                gameMetadata.getPlayerFieldMappingStrategy()
            );
            
            lobby.setGameSessionId(createdSessionId);
            saveLobbyPorts.forEach(port -> port.saveLobby(lobby));
            
            lobby.commitEvents();
            
            String gameUrl = gameMetadata.buildGameUrl(createdSessionId);
            
            return new StartGameResponse(createdSessionId, gameUrl);
        }
    }
    
    private String extractBaseUrl(String gameUrlTemplate) {
        int pathStart = gameUrlTemplate.indexOf('/', gameUrlTemplate.indexOf("://") + 3);
        if (pathStart > 0) {
            return gameUrlTemplate.substring(0, pathStart);
        }
        return gameUrlTemplate;
    }
}
