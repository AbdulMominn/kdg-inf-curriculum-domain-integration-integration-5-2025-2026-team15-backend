package com.banditgames.platform.games.domain;

import com.banditgames.platform.common.events.DomainEvent;
import com.banditgames.platform.common.events.GameRegisteredEvent;
import com.banditgames.platform.common.events.GameUpdatedEvent;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
public class Game {
    private GameId id;
    private String name;
    private String author;
    private String rules;
    private String description;
    private String thumbnailUrl;
    private List<String> images;
    private Set<String> tags;
    private int estimatedPlaytimeMinutes;
    private Genre genre;
    private List<Achievement> achievements;
    private GameConfiguration configuration;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
    
    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();

    public Game(GameId id, String name, String author, String rules, String description, 
                String thumbnailUrl, List<String> images, Set<String> tags, 
                int estimatedPlaytimeMinutes, Genre genre, GameConfiguration configuration) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.rules = rules;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.images = images != null ? new ArrayList<>(images) : new ArrayList<>();
        this.tags = tags != null ? new HashSet<>(tags) : new HashSet<>();
        this.estimatedPlaytimeMinutes = estimatedPlaytimeMinutes;
        this.genre = genre;
        this.configuration = configuration;
        this.achievements = new ArrayList<>();
        this.active = true;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        
        this.uncommittedEvents.add(new GameRegisteredEvent(
            id.id(),
            name,
            configuration.getFrontendUrl(),
            configuration.getMinPlayers(),
            configuration.getMaxPlayers()
        ));
    }
    
    private Game(GameId id, String name, String backendUrl, Genre genre, String author, List<String> images, String rules, String description, int estimatedPlaytimeMinutes, int minPlayers, int maxPlayers) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.rules = rules;
        this.description = description;
        this.thumbnailUrl = null;
        this.images = images != null ? new ArrayList<>(images) : new ArrayList<>();
        this.tags = new HashSet<>();
        this.estimatedPlaytimeMinutes = estimatedPlaytimeMinutes;
        this.genre = genre;
        this.achievements = new ArrayList<>();
        this.configuration = backendUrl != null ? new GameConfiguration(null, backendUrl, minPlayers, maxPlayers, estimatedPlaytimeMinutes, "INDEXED") : null;
        this.active = false; // not active until fully registered
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }
    
    public static Game registerName(String name, String backendUrl, Genre genre, String author, List<String> images, String rules, String description, int estimatedPlaytimeMinutes, int minPlayers, int maxPlayers) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Game name cannot be empty");
        }
        if (genre == null) {
            throw new IllegalArgumentException("Game genre cannot be null");
        }
        if (minPlayers < 1 || maxPlayers < minPlayers) {
            throw new IllegalArgumentException("Invalid player range");
        }
        return new Game(new GameId(), name, backendUrl, genre, author, images, rules, description, estimatedPlaytimeMinutes, minPlayers, maxPlayers);
    }

    public Game(GameId id, String name, String author, String rules, String description, 
                String thumbnailUrl, List<String> images, Set<String> tags, 
                int estimatedPlaytimeMinutes, Genre genre, List<Achievement> achievements, 
                GameConfiguration configuration, boolean active, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.rules = rules;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.images = images != null ? new ArrayList<>(images) : new ArrayList<>();
        this.tags = tags != null ? new HashSet<>(tags) : new HashSet<>();
        this.estimatedPlaytimeMinutes = estimatedPlaytimeMinutes;
        this.genre = genre;
        this.achievements = new ArrayList<>(achievements);
        this.configuration = configuration;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void updateDetails(String name, String author, String rules, String description, 
                            String thumbnailUrl, Genre genre, int estimatedPlaytimeMinutes) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Game name cannot be empty");
        }
        this.name = name;
        this.author = author;
        this.rules = rules;
        this.description = description;
        this.thumbnailUrl = thumbnailUrl;
        this.genre = genre;
        this.estimatedPlaytimeMinutes = estimatedPlaytimeMinutes;
        this.updatedAt = Instant.now();
        
        this.uncommittedEvents.add(new GameUpdatedEvent(
            id.id(),
            name,
            configuration.getFrontendUrl(),
            configuration.getMinPlayers(),
            configuration.getMaxPlayers(),
            active
        ));
    }
    
    public void completeRegistration(String frontendUrl, String pictureUrl, List<Achievement> achievements) {
        if (this.active) {
            throw new IllegalStateException("Game is already fully registered");
        }
        
        this.thumbnailUrl = pictureUrl;
        this.achievements = new ArrayList<>(achievements);
        
        if (this.configuration != null) {
            this.configuration = new GameConfiguration(
                frontendUrl,
                this.configuration.getBackendUrl(),
                this.configuration.getMinPlayers(),
                this.configuration.getMaxPlayers(),
                this.configuration.getEstimatedPlayTime(),
                this.configuration.getPlayerFieldMappingStrategy()
            );
        } else {
            this.configuration = new GameConfiguration(frontendUrl, null, 0, 0, 0, "INDEXED");
        }
        
        this.active = true;
        this.updatedAt = Instant.now();
        
        this.uncommittedEvents.add(new GameRegisteredEvent(
            id.id(),
            name,
            configuration.getFrontendUrl(),
            configuration.getMinPlayers(),
            configuration.getMaxPlayers()
        ));
    }

    public void addImage(String imageUrl) {
        if (imageUrl != null && !imageUrl.isBlank()) {
            this.images.add(imageUrl);
            this.updatedAt = Instant.now();
        }
    }

    public void removeImage(String imageUrl) {
        this.images.remove(imageUrl);
        this.updatedAt = Instant.now();
    }

    public void addTag(String tag) {
        if (tag != null && !tag.isBlank()) {
            this.tags.add(tag.toLowerCase());
            this.updatedAt = Instant.now();
        }
    }

    public void removeTag(String tag) {
        this.tags.remove(tag.toLowerCase());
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
        
        this.uncommittedEvents.add(new GameUpdatedEvent(
            id.id(),
            name,
            configuration.getFrontendUrl(),
            configuration.getMinPlayers(),
            configuration.getMaxPlayers(),
            active
        ));
    }

    public void activate() {
        this.active = true;
        this.updatedAt = Instant.now();
        
        this.uncommittedEvents.add(new GameUpdatedEvent(
            id.id(),
            name,
            configuration.getFrontendUrl(),
            configuration.getMinPlayers(),
            configuration.getMaxPlayers(),
            true
        ));
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = Instant.now();
        
        this.uncommittedEvents.add(new GameUpdatedEvent(
            id.id(),
            name,
            configuration.getFrontendUrl(),
            configuration.getMinPlayers(),
            configuration.getMaxPlayers(),
            false
        ));
    }

    public int getTotalAchievementPoints() {
        return achievements.stream()
            .mapToInt(Achievement::getPoints)
            .sum();
    }
    
    public List<DomainEvent> getUncommittedEvents() {
        return new ArrayList<>(uncommittedEvents);
    }
    
    public void commitEvents() {
        uncommittedEvents.clear();
    }
}