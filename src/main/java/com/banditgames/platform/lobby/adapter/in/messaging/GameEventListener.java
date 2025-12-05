package com.banditgames.platform.lobby.adapter.in.messaging;

import com.banditgames.platform.common.events.GameRegisteredEvent;
import com.banditgames.platform.common.events.GameUpdatedEvent;
import com.banditgames.platform.lobby.adapter.out.GameMetadataJpaAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Event listener for game events published by the Game context.
 * This adapter listens to Spring application events and builds a local
 * read model (projection) of game metadata for the Lobby context.
 * 
 * This follows event sourcing principles:
 * - Events are stored in an event store
 * - Current state is rebuilt from events
 * - No direct dependency on Game context
 */
@Component
public class GameEventListener {
    
    private static final Logger log = LoggerFactory.getLogger(GameEventListener.class);
    
    private final GameMetadataJpaAdapter gameMetadataAdapter;
    
    public GameEventListener(GameMetadataJpaAdapter gameMetadataAdapter) {
        this.gameMetadataAdapter = gameMetadataAdapter;
    }
    
    @EventListener
    @Transactional
    public void handleGameRegistered(GameRegisteredEvent event) {
        log.info("Lobby context received GameRegisteredEvent for game: {}", event.gameId());
        
        try {
            gameMetadataAdapter.saveEvent(event);
            log.info("Game metadata stored in lobby context for game: {}", event.gameId());
        } catch (Exception e) {
            log.error("Error storing game metadata event: {}", event, e);
            throw e;
        }
    }
    
    @EventListener
    @Transactional
    public void handleGameUpdated(GameUpdatedEvent event) {
        log.info("Lobby context received GameUpdatedEvent for game: {}", event.gameId());
        
        try {
            gameMetadataAdapter.saveEvent(event);
            log.info("Game metadata updated in lobby context for game: {}", event.gameId());
        } catch (Exception e) {
            log.error("Error updating game metadata event: {}", event, e);
            throw e;
        }
    }
}
