package com.banditgames.platform.lobby.domain;

import com.banditgames.platform.games.domain.GameId;
import lombok.Getter;

import java.time.Instant;

@Getter
public class GameMetadata {
    private final GameId gameId;
    private final String gameName;
    private final String gameUrlTemplate;
    private final int minPlayers;
    private final int maxPlayers;
    private final boolean isActive;
    private final String playerFieldMappingStrategy;
    private final Instant lastUpdated;
    
    public GameMetadata(GameId gameId, String gameName, String gameUrlTemplate,
                       int minPlayers, int maxPlayers, boolean isActive) {
        this(gameId, gameName, gameUrlTemplate, minPlayers, maxPlayers, isActive, "INDEXED");
    }
    
    public GameMetadata(GameId gameId, String gameName, String gameUrlTemplate,
                       int minPlayers, int maxPlayers, boolean isActive, String playerFieldMappingStrategy) {
        this.gameId = gameId;
        this.gameName = gameName;
        this.gameUrlTemplate = gameUrlTemplate;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.isActive = isActive;
        this.playerFieldMappingStrategy = playerFieldMappingStrategy != null ? playerFieldMappingStrategy : "INDEXED";
        this.lastUpdated = Instant.now();
    }
    
    public String buildGameUrl(String sessionId) {
        return gameUrlTemplate.replace("{sessionId}", sessionId);
    }
}
