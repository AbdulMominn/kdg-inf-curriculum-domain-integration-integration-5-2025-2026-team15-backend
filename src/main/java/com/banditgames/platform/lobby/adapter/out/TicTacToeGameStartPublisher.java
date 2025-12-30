package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.banditgames.platform.common.config.RabbitMQTopology.GAME_EXCHANGE;

/**
 * Publishes game.start events to RabbitMQ for Tic-Tac-Toe game service integration.
 * Maps lobby participants to Tic-Tac-Toe format with X/O player assignments.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TicTacToeGameStartPublisher {
    
    private static final String GAME_START_ROUTING_KEY = "game.start";
    
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    
    /**
     * Publishes a game.start event for Tic-Tac-Toe game.
     * 
     * @param lobby The lobby containing participants and game configuration
     * @param gameSessionId The unique session identifier
     */
    public void publishGameStart(Lobby lobby, String gameSessionId) {
        try {
            List<LobbyParticipant> participants = lobby.getParticipants();
            
            if (participants.size() < 2) {
                throw new IllegalStateException("Tic-Tac-Toe requires at least 2 players");
            }
            
            // Assign X and O players (first participant = X, second = O)
            LobbyParticipant playerX = participants.get(0);
            LobbyParticipant playerO = participants.get(1);
            
            // Extract game options from lobby settings
            Map<String, Object> options = lobby.getSettings().getGameOptions();
            boolean vsCpu = options.getOrDefault("vsCpu", false).equals(true);
            String cpuSkill = options.getOrDefault("cpuSkill", "EASY").toString();
            
            // Build event payload (send as object so Jackson serializes it as JSON object)
            Map<String, Object> eventPayload = new HashMap<>();
            eventPayload.put("game_id", gameSessionId);
            eventPayload.put("X_player_id", playerX.getPlayerId().id().toString());
            eventPayload.put("X_player_name", playerX.getDisplayName());
            eventPayload.put("O_player_id", playerO.getPlayerId().id().toString());
            eventPayload.put("O_player_name", playerO.getDisplayName());
            eventPayload.put("vs_cpu", vsCpu);
            // normalize cpu skill to lower-case to match game service validation ('easy'|'medium'|'hard')
            eventPayload.put("cpu_skill", cpuSkill.toLowerCase());
            
            // For single player mode, determine which player is human
            if (vsCpu) {
                // If only one real player, they should be marked with player_mark
                String playerMark = options.getOrDefault("playerMark", "X").toString();
                eventPayload.put("player_mark", playerMark);
            }
            
            log.info("Publishing game.start event for Tic-Tac-Toe session: {}", gameSessionId);
            log.debug("Event payload: {}", eventPayload);
            
            // Send the Map directly so the message body is a JSON object (not a JSON string inside a JSON string)
            rabbitTemplate.convertAndSend(GAME_EXCHANGE, GAME_START_ROUTING_KEY, eventPayload);
            
            log.info("Successfully published game.start event for session: {}", gameSessionId);
            
        } catch (Exception e) {
            log.error("Failed to publish game.start event for session: {}", gameSessionId, e);
            throw new RuntimeException("Failed to publish game start event", e);
        }
    }
}
