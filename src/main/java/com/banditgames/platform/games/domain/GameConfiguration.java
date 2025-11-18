package com.banditgames.platform.games.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
public class GameConfiguration {
    private String gameUrl;
    private int minPlayers;
    private int maxPlayers;
    private int estimatedPlayTime;

    public GameConfiguration(String gameUrl, int minPlayers, int maxPlayers, int estimatedPlayTime) {
        this.gameUrl = gameUrl;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.estimatedPlayTime = estimatedPlayTime;
    }

    public void updateUrl(String gameUrl) {
        if (gameUrl == null || gameUrl.isBlank()) {
            throw new IllegalArgumentException("Game URL cannot be empty");
        }
        this.gameUrl = gameUrl;
    }

    public void updatePlayerRange(int minPlayers, int maxPlayers) {
        if (minPlayers < 1 || maxPlayers < minPlayers) {
            throw new IllegalArgumentException("Invalid player range");
        }
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
    }
}