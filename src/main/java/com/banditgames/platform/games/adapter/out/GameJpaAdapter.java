package com.banditgames.platform.games.adapter.out;

import com.banditgames.platform.games.domain.*;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class GameJpaAdapter implements LoadGamePort, SaveGamePort {
    
    private final GameJpaRepository gameRepository;
    
    public GameJpaAdapter(GameJpaRepository gameRepository) {
        this.gameRepository = gameRepository;
    }
    
    @Override
    public Optional<Game> loadGame(GameId gameId) {
        return gameRepository.findById(gameId.id())
            .map(this::toDomain);
    }
    
    @Override
    public Optional<Game> loadGameByName(String name) {
        return gameRepository.findByName(name)
            .map(this::toDomain);
    }
    
    @Override
    public List<Game> loadAllGames() {
        return gameRepository.findAll().stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Game> loadActiveGames() {
        return gameRepository.findByActive(true).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Game> loadGamesByGenre(String genre) {
        return gameRepository.findByGenre(Genre.valueOf(genre)).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Game> searchGamesByName(String query) {
        return gameRepository.findByNameContainingIgnoreCase(query).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public Game saveGame(Game game) {
        GameJpaEntity entity = gameRepository.findById(game.getId().id())
            .orElseGet(GameJpaEntity::new);
        
        toEntity(game, entity);
        gameRepository.save(entity);
        return game;
    }
    
    private Game toDomain(GameJpaEntity entity) {
        List<Achievement> achievements = entity.getAchievements().stream()
            .map(this::achievementToDomain)
            .collect(Collectors.toList());
        
        GameConfiguration configuration = new GameConfiguration(
            entity.getConfiguration().getFrontendUrl(),
            entity.getConfiguration().getMinPlayers(),
            entity.getConfiguration().getMaxPlayers(),
            entity.getConfiguration().getEstimatedPlayTime()
        );
        
        return new Game(
            new GameId(entity.getId()),
            entity.getName(),
            entity.getAuthor(),
            entity.getRules(),
            entity.getDescription(),
            entity.getThumbnailUrl(),
            new ArrayList<>(entity.getImages()),
            new HashSet<>(entity.getTags()),
            entity.getEstimatedPlaytimeMinutes(),
            entity.getGenre(),
            achievements,
            configuration,
            entity.isActive(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
    
    private Achievement achievementToDomain(AchievementJpaEntity entity) {
        return new Achievement(
            new AchievementId(entity.getId()),
            entity.getAchievementName(),
            entity.getAchievementDescription(),
            entity.getImageUrl(),
            entity.getPoints()
        );
    }
    
    private void toEntity(Game game, GameJpaEntity entity) {
        entity.setId(game.getId().id());
        entity.setName(game.getName());
        entity.setAuthor(game.getAuthor());
        entity.setRules(game.getRules());
        entity.setDescription(game.getDescription());
        entity.setThumbnailUrl(game.getThumbnailUrl());
        entity.setImages(new ArrayList<>(game.getImages()));
        entity.setTags(new HashSet<>(game.getTags()));
        entity.setEstimatedPlaytimeMinutes(game.getEstimatedPlaytimeMinutes());
        entity.setGenre(game.getGenre());
        entity.setActive(game.isActive());
        entity.setCreatedAt(game.getCreatedAt());
        entity.setUpdatedAt(game.getUpdatedAt());
        
        GameConfigurationEmbeddable configEmbeddable = new GameConfigurationEmbeddable(
            game.getConfiguration().getFrontendUrl(),
            game.getConfiguration().getBackendUrl(),
            game.getConfiguration().getMinPlayers(),
            game.getConfiguration().getMaxPlayers(),
            game.getConfiguration().getEstimatedPlayTime()
        );
        entity.setConfiguration(configEmbeddable);
        
        entity.getAchievements().clear();
        game.getAchievements().forEach(achievement -> {
            AchievementJpaEntity achievementEntity = new AchievementJpaEntity();
            achievementEntity.setId(achievement.getId().id());
            achievementEntity.setAchievementName(achievement.getAchievementName());
            achievementEntity.setAchievementDescription(achievement.getAchievementDescription());
            achievementEntity.setImageUrl(achievement.getImageUrl());
            achievementEntity.setPoints(achievement.getPoints());
            achievementEntity.setGameId(game.getId().id());
            entity.getAchievements().add(achievementEntity);
        });
    }
}