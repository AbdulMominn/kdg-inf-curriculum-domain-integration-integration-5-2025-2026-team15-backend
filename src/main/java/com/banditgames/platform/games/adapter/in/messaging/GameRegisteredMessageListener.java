package com.banditgames.platform.games.adapter.in.messaging;

import com.banditgames.platform.games.adapter.in.messaging.dto.GameRegisteredMessage;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.port.in.CompleteGameRegistrationCommand;
import com.banditgames.platform.games.port.in.CompleteGameRegistrationUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameRegisteredMessageListener {
    
    private static final Logger log = LoggerFactory.getLogger(GameRegisteredMessageListener.class);
    
    private final CompleteGameRegistrationUseCase completeGameRegistrationUseCase;
    
    public GameRegisteredMessageListener(CompleteGameRegistrationUseCase completeGameRegistrationUseCase) {
        this.completeGameRegistrationUseCase = completeGameRegistrationUseCase;
    }
    
    @RabbitListener(queues = "game.registered.queue")
    public void handleGameRegistered(GameRegisteredMessage message) {
        log.info("Received GAME_REGISTERED message for game: {}", message.registrationId());
        
        try {
            if (message.messageType() == null || !message.messageType().equals("GAME_REGISTERED")) {
                log.warn("Ignoring message with unexpected type: {}", message.messageType());
                return;
            }
            
            List<CompleteGameRegistrationCommand.AchievementData> achievements = 
                message.availableAchievements() != null 
                    ? message.availableAchievements().stream()
                        .map(a -> new CompleteGameRegistrationCommand.AchievementData(a.code(), a.description()))
                        .toList()
                    : List.of();
            
            CompleteGameRegistrationCommand command = new CompleteGameRegistrationCommand(
                GameId.of(message.registrationId().toString()),
                message.frontendUrl(),
                message.pictureUrl(),
                achievements
            );
            
            completeGameRegistrationUseCase.completeRegistration(command);
            log.info("Successfully completed game registration for: {}", message.registrationId());
            
        } catch (IllegalStateException e) {
            // If the game is already fully registered, treat the message as consumed so it won't be retried
            if (e.getMessage() != null && e.getMessage().contains("already fully registered")) {
                log.debug("Ignoring GAME_REGISTERED for already-registered game {}: {}", message.registrationId(), e.getMessage());
                return;
            }
            // Otherwise rethrow to fail the listener
            log.error("Failed to process GAME_REGISTERED message for game: {}", message.registrationId(), e);
            throw e;
        } catch (Exception e) {
            log.error("Failed to process GAME_REGISTERED message for game: {}", message.registrationId(), e);
            throw e;
        }
    }
}
