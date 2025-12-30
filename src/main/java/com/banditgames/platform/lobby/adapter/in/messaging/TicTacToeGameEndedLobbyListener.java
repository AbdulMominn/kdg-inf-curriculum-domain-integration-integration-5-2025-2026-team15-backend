package com.banditgames.platform.lobby.adapter.in.messaging;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import com.banditgames.platform.players.domain.PlayerId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.banditgames.platform.common.config.RabbitMQTopology.TICTACTOE_GAME_ENDED_LOBBY_QUEUE;

/**
 * Listens for game.ended events from Tic-Tac-Toe service in the lobby context.
 * Updates lobby status and winner. Does NOT update player stats - that's handled
 * by the player context listener to maintain proper separation of concerns.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TicTacToeGameEndedLobbyListener {
    
    private final LoadLobbyPort loadLobbyPort;
    private final List<SaveLobbyPort> saveLobbyPorts;
    
    @RabbitListener(queues = TICTACTOE_GAME_ENDED_LOBBY_QUEUE)
    @Transactional
    public void handleGameEnded(TicTacToeGameEndedMessage message) {
        log.info("[Lobby Context] Received game.ended event for game session: {}, result: {}", 
                 message.game_id(), message.result());
        
        try {
            // Find lobby by game session ID
            Lobby lobby = loadLobbyPort.loadLobbyByGameSessionId(message.game_id())
                .orElseThrow(() -> new IllegalStateException(
                    "Lobby not found for game session: " + message.game_id()));
            
            // Update lobby status based on game result
            if ("TIE".equals(message.result())) {
                lobby.markGameEndedAsTie();
            } else if ("WIN".equals(message.result()) && message.winner_player_id() != null) {
                PlayerId winnerId = new PlayerId(message.winner_player_id());
                lobby.markGameEnded(winnerId);
            } else if (message.winner_player_id() != null) {
                // Some game services may publish winner id without a result field. Prefer explicit winner if present.
                log.warn("Result field missing or null but winner_player_id present for session {}. Using winner id.", message.game_id());
                PlayerId winnerId = new PlayerId(message.winner_player_id());
                lobby.markGameEnded(winnerId);
            } else {
                log.warn("Unknown game result type: {}", message.result());
                lobby.markGameEndedAsTie();
            }
            
            saveLobbyPorts.forEach(port -> port.saveLobby(lobby));
            
            log.info("[Lobby Context] Successfully processed game.ended event for lobby {}", 
                     lobby.getId().id());
            
        } catch (Exception e) {
            log.error("[Lobby Context] Error processing game.ended event for session: {}", 
                     message.game_id(), e);
            throw e;
        }
    }
}
