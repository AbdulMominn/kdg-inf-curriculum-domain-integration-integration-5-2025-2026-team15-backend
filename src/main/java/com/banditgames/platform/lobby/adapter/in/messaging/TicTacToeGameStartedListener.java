package com.banditgames.platform.lobby.adapter.in.messaging;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import com.banditgames.platform.players.domain.PlayerId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.banditgames.platform.common.config.RabbitMQTopology.TICTACTOE_GAME_STARTED_QUEUE;

/**
 * Listens for game.started events from Tic-Tac-Toe service and updates lobby with player game URLs.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TicTacToeGameStartedListener {
    
    private final LoadLobbyPort loadLobbyPort;
    private final List<SaveLobbyPort> saveLobbyPorts;
    
    @RabbitListener(queues = TICTACTOE_GAME_STARTED_QUEUE)
    @Transactional
    public void handleGameStarted(TicTacToeGameStartedMessage message) {
        log.info("Received game.started event for game session: {}", message.game_id());
        
        try {
            // Find lobby by game session ID
            Lobby lobby = findLobbyByGameSessionId(message.game_id())
                .orElseThrow(() -> new IllegalStateException(
                    "Lobby not found for game session: " + message.game_id()));
            
            // Map URLs to players based on participant order (X = first, O = second)
            List<LobbyParticipant> participants = lobby.getParticipants();
            if (participants.size() < 2) {
                throw new IllegalStateException("Tic-Tac-Toe lobby must have at least 2 participants");
            }
            
            Map<PlayerId, String> playerGameUrls = new HashMap<>();
            playerGameUrls.put(participants.get(0).getPlayerId(), message.url_x());
            playerGameUrls.put(participants.get(1).getPlayerId(), message.url_o());
            
            lobby.setPlayerGameUrls(playerGameUrls);
            try {
                lobby.markGameStarted();
            } catch (com.banditgames.platform.lobby.domain.exceptions.InvalidLobbyStateException e) {
                log.warn("Lobby {} not in STARTING state; forcing IN_GAME state: {}", lobby.getId().id(), e.getMessage());
                lobby.markGameStartedForce();
            }

            saveLobbyPorts.forEach(port -> port.saveLobby(lobby));

            log.info("Successfully updated lobby {} with game URLs and marked as IN_GAME", 
                     lobby.getId().id());
            
        } catch (Exception e) {
            log.error("Error processing game.started event for session: {}", 
                     message.game_id(), e);
            throw e;
        }
    }
    
    private java.util.Optional<Lobby> findLobbyByGameSessionId(String gameSessionId) {
        return loadLobbyPort.loadLobbyByGameSessionId(gameSessionId);
    }
}
