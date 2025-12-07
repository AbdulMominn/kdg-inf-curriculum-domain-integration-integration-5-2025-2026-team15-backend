package com.banditgames.platform.games.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
public class GameConfiguration {
    private String frontendUrl;
    private String backendUrl;
    private int minPlayers;
    private int maxPlayers;
    private int estimatedPlayTime;
    private String playerFieldMappingStrategy;

    public GameConfiguration(String frontendUrl, int minPlayers, int maxPlayers, int estimatedPlayTime) {
        this(frontendUrl, null, minPlayers, maxPlayers, estimatedPlayTime, "INDEXED");
    }
    
    public GameConfiguration(String frontendUrl, int minPlayers, int maxPlayers, int estimatedPlayTime, String playerFieldMappingStrategy) {
        this(frontendUrl, null, minPlayers, maxPlayers, estimatedPlayTime, playerFieldMappingStrategy);
    }
    
    public GameConfiguration(String frontendUrl, String backendUrl, int minPlayers, int maxPlayers, int estimatedPlayTime, String playerFieldMappingStrategy) {
        this.frontendUrl = frontendUrl;
        this.backendUrl = backendUrl;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.estimatedPlayTime = estimatedPlayTime;
        this.playerFieldMappingStrategy = playerFieldMappingStrategy != null ? playerFieldMappingStrategy : "INDEXED";
    }

    public void updateUrl(String frontendUrl) {
        if (frontendUrl == null || frontendUrl.isBlank()) {
            throw new IllegalArgumentException("Frontend URL cannot be empty");
        }
        this.frontendUrl = frontendUrl;
    }
    
    public void updateBackendUrl(String backendUrl) {
        this.backendUrl = backendUrl;
    }

    public void updatePlayerRange(int minPlayers, int maxPlayers) {
        if (minPlayers < 1 || maxPlayers < minPlayers) {
            throw new IllegalArgumentException("Invalid player range");
        }
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
    }
}