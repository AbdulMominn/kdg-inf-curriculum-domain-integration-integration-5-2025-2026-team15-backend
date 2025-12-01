package com.banditgames.platform.lobby.adapter.out.external;

import java.util.UUID;

/**
 * Configuration for connecting to an external game.
 * Each game type can have its own configuration.
 */
public record ExternalGameClientConfig(
    UUID gameId,
    String baseUrl,
    String createGamePath,
    String updatePlayersPath,
    String registerGamePath
) {
    public String getCreateGameUrl() {
        return baseUrl + createGamePath;
    }
    
    public String getUpdatePlayersUrl(String externalGameId) {
        return baseUrl + updatePlayersPath.replace("{gameId}", externalGameId);
    }
    
    public String getRegisterGameUrl(String externalGameId) {
        return baseUrl + registerGamePath.replace("{gameId}", externalGameId);
    }
}