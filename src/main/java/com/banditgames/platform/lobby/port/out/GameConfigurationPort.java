package com.banditgames.platform.lobby.port.out;

import java.util.Optional;
import java.util.UUID;

public interface GameConfigurationPort {
    
    Optional<GameConfig> getGameConfiguration(UUID gameId);
    
    boolean isGameActive(UUID gameId);
    
    record GameConfig(
        UUID gameId,
        String gameName,
        String gameUrl,
        int minPlayers,
        int maxPlayers,
        boolean supportsAi
    ) {}
}