package com.banditgames.platform.games.adapter.out;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Publishes domain events to Spring's event bus.
 * This adapter ensures events are published AFTER the domain state is persisted
 * to maintain consistency.
 */
@Component
public class GameEventPublisher implements SaveGamePort {
    
    private final ApplicationEventPublisher applicationEventPublisher;
    
    public GameEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
    
    @Override
    public Game saveGame(Game game) {
        // Publish uncommitted events to Spring event bus
        game.getUncommittedEvents().forEach(applicationEventPublisher::publishEvent);
        return game;
    }
}
