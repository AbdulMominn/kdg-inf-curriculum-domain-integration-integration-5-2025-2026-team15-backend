package com.banditgames.platform.lobby.adapter.in.messaging;

import com.banditgames.platform.lobby.port.in.HandleGameEndedCommand;
import com.banditgames.platform.lobby.port.in.HandleGameEndedUseCase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ExternalGameEventListener {

    private static final Logger log = LoggerFactory.getLogger(ExternalGameEventListener.class);

    private final HandleGameEndedUseCase handleGameEndedUseCase;
    private final ObjectMapper objectMapper;

    public ExternalGameEventListener(HandleGameEndedUseCase handleGameEndedUseCase,
                                      ObjectMapper objectMapper) {
        this.handleGameEndedUseCase = handleGameEndedUseCase;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "platform.external-games.queue")
    public void handleExternalGameEvent(String message) {
        try {
            JsonNode jsonNode = objectMapper.readTree(message);
            String messageType = jsonNode.path("messageType").asText();

            log.debug("Received external game event of type: {}", messageType);

            switch (messageType) {
                case "GAME_CREATED" -> handleGameCreated(jsonNode);
                case "GAME_ENDED" -> handleGameEnded(jsonNode);
                case "MOVE_MADE" -> handleMoveMade(jsonNode);
                case "GAME_REGISTERED" -> handleGameRegistered(jsonNode);
                default -> log.warn("Unknown external game event type: {}", messageType);
            }

        } catch (Exception e) {
            log.error("Error processing external game event: {}", message, e);
        }
    }

    private void handleGameCreated(JsonNode jsonNode) {
        try {
            GameCreatedEvent event = objectMapper.treeToValue(jsonNode, GameCreatedEvent.class);
            log.info("External game created: {}", event.gameId());
        } catch (Exception e) {
            log.error("Error handling game created event", e);
        }
    }

    private void handleGameEnded(JsonNode jsonNode) {
        try {
            GameEndedEvent event = objectMapper.treeToValue(jsonNode, GameEndedEvent.class);
            log.info("External game ended: {}, winner: {}", event.gameId(), event.winner());

            HandleGameEndedCommand command = ExternalGameEventTranslator.toHandleGameEndedCommand(event);
            handleGameEndedUseCase.handleGameEnded(command);

        } catch (Exception e) {
            log.error("Error handling game ended event", e);
        }
    }

    private void handleMoveMade(JsonNode jsonNode) {
        try {
            MoveMadeEvent event = objectMapper.treeToValue(jsonNode, MoveMadeEvent.class);
            log.debug("Move made in game {}: {} by {}", 
                     event.gameId(), event.notation(), event.player());
        } catch (Exception e) {
            log.error("Error handling move made event", e);
        }
    }

    private void handleGameRegistered(JsonNode jsonNode) {
        try {
            GameRegisteredEvent event = objectMapper.treeToValue(jsonNode, GameRegisteredEvent.class);
            log.info("Game registered with {} achievements", 
                     event.availableAchievements() != null ? event.availableAchievements().size() : 0);
        } catch (Exception e) {
            log.error("Error handling game registered event", e);
        }
    }
}