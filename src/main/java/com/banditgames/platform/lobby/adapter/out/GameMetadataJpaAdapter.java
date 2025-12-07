package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.common.events.EventCatalog;
import com.banditgames.platform.common.events.GameRegisteredEvent;
import com.banditgames.platform.common.events.GameUpdatedEvent;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.lobby.domain.GameMetadata;
import com.banditgames.platform.lobby.port.out.LoadGameMetadataPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class GameMetadataJpaAdapter implements LoadGameMetadataPort {
    
    private final GameMetadataEventJpaRepository repository;
    
    public GameMetadataJpaAdapter(GameMetadataEventJpaRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public Optional<GameMetadata> loadGameMetadata(GameId gameId) {
        List<GameMetadataEventJpaEntity> events = repository.findByGameIdOrderByEventPitAsc(gameId.id());
        
        if (events.isEmpty()) {
            return Optional.empty();
        }
        
        return Optional.of(rebuildFromEvents(events));
    }
    
    private GameMetadata rebuildFromEvents(List<GameMetadataEventJpaEntity> events) {
        GameMetadataEventJpaEntity latestEvent = events.get(events.size() - 1);
        
        return new GameMetadata(
            new GameId(latestEvent.getGameId()),
            latestEvent.getGameName(),
            latestEvent.getFrontendUrl(),
            latestEvent.getMinPlayers(),
            latestEvent.getMaxPlayers(),
            latestEvent.isActive(),
            latestEvent.getPlayerFieldMappingStrategy()
        );
    }
    
    public void saveEvent(GameRegisteredEvent event) {
        GameMetadataEventJpaEntity entity = new GameMetadataEventJpaEntity(
            event.uuid(),
            event.eventPit(),
            event.eventCatalog().name(),
            event.gameId(),
            event.gameName(),
            event.gameUrl(),
            null,
            event.minPlayers(),
            event.maxPlayers(),
            true,
            "CHESS"
        );
        repository.save(entity);
    }
    
    public void saveEvent(GameUpdatedEvent event) {
        GameMetadataEventJpaEntity entity = new GameMetadataEventJpaEntity(
            event.uuid(),
            event.eventPit(),
            event.eventCatalog().name(),
            event.gameId(),
            event.gameName(),
            event.gameUrl(),
            null,
            event.minPlayers(),
            event.maxPlayers(),
            event.isActive(),
            "CHESS"
        );
        repository.save(entity);
    }
}
