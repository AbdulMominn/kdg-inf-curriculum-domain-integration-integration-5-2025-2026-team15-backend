package com.banditgames.platform.games.domain;

import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Game {
    private GameId id;
    private String name;
    private String description;
    private String thumbnailUrl;
    private Genre genre;
    private List<Achievement> achievements;
    private GameConfiguration configuration;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    public Game(GameId id, String name, String description, String thumbnailUrl, 
                Genre genre, GameConfiguration configuration) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.genre = genre;
        this.configuration = configuration;
        this.achievements = new ArrayList<>();
        this.active = true;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public Game(GameId id, String name, String description, String thumbnailUrl, 
                Genre genre, List<Achievement> achievements, GameConfiguration configuration,
                boolean active, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.genre = genre;
        this.achievements = new ArrayList<>(achievements);
        this.configuration = configuration;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void updateDetails(String name, String description, String thumbnailUrl, Genre genre) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Game name cannot be empty");
        }
        this.name = name;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.genre = genre;
        this.updatedAt = Instant.now();
    }

    public void addAchievement(Achievement achievement) {
        if (achievement == null) {
            throw new IllegalArgumentException("Achievement cannot be null");
        }
        this.achievements.add(achievement);
        this.updatedAt = Instant.now();
    }

    public void removeAchievement(AchievementId achievementId) {
        this.achievements.removeIf(a -> a.getId().equals(achievementId));
        this.updatedAt = Instant.now();
    }

    public void updateConfiguration(GameConfiguration configuration) {
        this.configuration = configuration;
        this.updatedAt = Instant.now();
    }

    public void activate() {
        this.active = true;
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = Instant.now();
    }

    public int getTotalAchievementPoints() {
        return achievements.stream()
            .mapToInt(Achievement::getPoints)
            .sum();
    }
}