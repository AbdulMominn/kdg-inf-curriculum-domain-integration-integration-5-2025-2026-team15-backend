package com.banditgames.platform.lobby.adapter.out.external;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Provides configuration for external games.
 * Configuration is loaded from application properties.
 */
@Component
@ConfigurationProperties(prefix = "platform.external-games")
public class ExternalGameConfigurationProvider {

    private Map<String, GameClientProperties> clients = new HashMap<>();

    public Map<String, GameClientProperties> getClients() {
        return clients;
    }

    public void setClients(Map<String, GameClientProperties> clients) {
        this.clients = clients;
    }

    public Optional<ExternalGameClientConfig> getConfigForGame(UUID gameId) {
        return clients.values().stream()
            .filter(props -> gameId.equals(props.getGameId()))
            .findFirst()
            .map(props -> new ExternalGameClientConfig(
                props.getGameId(),
                props.getBaseUrl(),
                props.getCreateGamePath(),
                props.getUpdatePlayersPath(),
                props.getRegisterGamePath()
            ));
    }

    public static class GameClientProperties {
        private UUID gameId;
        private String baseUrl;
        private String createGamePath = "/api/games/{gameId}";
        private String updatePlayersPath = "/api/games/{gameId}";
        private String registerGamePath = "/api/platform/register/{gameId}";

        public UUID getGameId() { return gameId; }
        public void setGameId(UUID gameId) { this.gameId = gameId; }
        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getCreateGamePath() { return createGamePath; }
        public void setCreateGamePath(String createGamePath) { this.createGamePath = createGamePath; }
        public String getUpdatePlayersPath() { return updatePlayersPath; }
        public void setUpdatePlayersPath(String updatePlayersPath) { this.updatePlayersPath = updatePlayersPath; }
        public String getRegisterGamePath() { return registerGamePath; }
        public void setRegisterGamePath(String registerGamePath) { this.registerGamePath = registerGamePath; }
    }
}