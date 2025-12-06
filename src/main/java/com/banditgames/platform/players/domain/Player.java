package com.banditgames.platform.players.domain;

import lombok.Getter;

import java.time.Instant;

@Getter
public class Player {
    private PlayerId id;
    private String username;
    private String displayName;
    private String email;
    private PlayerStats stats;
    private PlayerSettings settings;
    private Instant createdAt;
    private Instant lastSeen;

    public Player(PlayerId id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.displayName = username;
        this.stats = PlayerStats.initial();
        this.settings = PlayerSettings.defaults();
        this.createdAt = Instant.now();
        this.lastSeen = Instant.now();
    }

    public Player(PlayerId id, String username, String displayName, String email, PlayerSettings settings) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.settings = settings;
        this.stats = PlayerStats.initial();
        this.lastSeen = Instant.now();
        this.createdAt = Instant.now();
    }

    public Player(PlayerId id, String username, String email, String displayName,
                  PlayerStats stats, PlayerSettings settings, Instant createdAt, Instant lastSeen) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.stats = stats;
        this.settings = settings;
        this.createdAt = createdAt;
        this.lastSeen = lastSeen;
    }

    public void updateDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name cannot be empty");
        }
        this.displayName = displayName;
    }

    public void updateLastSeen() {
        this.lastSeen = Instant.now();
    }

    public void recordGamePlayed(boolean won, boolean draw) {
        this.stats = stats.recordGame(won, draw);
    }

    public void updateSettings(PlayerSettings newSettings) {
        this.settings = newSettings;
    }
}