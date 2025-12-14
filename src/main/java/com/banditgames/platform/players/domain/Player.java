package com.banditgames.platform.players.domain;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class Player {
    private PlayerId id;
    private String username;
    private String displayName;
    private String email;
    private String avatarUrl;
    private String bio;
    private PlayerStats stats;
    private PlayerSettings settings;
    private List<PlayerAchievement> achievements;
    private Instant createdAt;
    private Instant lastSeen;

    public Player(PlayerId id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.displayName = username;
        this.stats = PlayerStats.initial();
        this.settings = PlayerSettings.defaults();
        this.achievements = new ArrayList<>();
        this.createdAt = Instant.now();
        this.lastSeen = Instant.now();
    }

    public Player(PlayerId id, String username, String displayName, String avatarUrl, String bio, String email, PlayerSettings settings) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.email = email;
        this.settings = settings;
        this.stats = PlayerStats.initial();
        this.lastSeen = Instant.now();
        this.createdAt = Instant.now();
    }

    // Momin(I) Added this adjust accordingly so that we don't have repetitive{code for the adapter}
    public Player(PlayerId id, String username, String email, String displayName,
                  PlayerStats stats, PlayerSettings settings, List<PlayerAchievement> achievements,
                  Instant createdAt, Instant lastSeen) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.stats = stats;
        this.settings = settings;
        this.achievements = new ArrayList<>(achievements);
        this.createdAt = createdAt;
        this.lastSeen = lastSeen;
    }

    public Player(PlayerId id, String username, String displayName, String email, String avatarUrl, String bio, PlayerStats stats, PlayerSettings settings, List<PlayerAchievement> achievements, Instant createdAt, Instant lastSeen) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.stats = stats;
        this.settings = settings;
        this.achievements = new ArrayList<>(achievements);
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

    public void unlockAchievement(PlayerAchievement achievement) {
        boolean alreadyUnlocked = achievements.stream()
            .anyMatch(a -> a.getAchievementType().equals(achievement.getAchievementType()) 
                        && a.getGameId().equals(achievement.getGameId()));
        
        if (!alreadyUnlocked) {
            this.achievements.add(achievement);
        }
    }

    public int getTotalAchievementPoints() {
        return achievements.size();
    }

    public List<PlayerAchievement> getAchievementsByGame(UUID gameId) {
        return achievements.stream()
            .filter(a -> a.getGameId().equals(gameId))
            .toList();
    }
}