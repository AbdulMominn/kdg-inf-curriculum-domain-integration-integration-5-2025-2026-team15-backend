package com.banditgames.platform.players.adapter.out;

import com.banditgames.platform.players.domain.PlayerAchievement;
import com.banditgames.platform.players.domain.PlayerAchievementId;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.port.out.LoadPlayerAchievementPort;
import com.banditgames.platform.players.port.out.SavePlayerAchievementPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class PlayerAchievementJpaAdapter implements LoadPlayerAchievementPort, SavePlayerAchievementPort {
    
    private final PlayerAchievementJpaRepository repository;
    
    public PlayerAchievementJpaAdapter(PlayerAchievementJpaRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public List<PlayerAchievement> loadPlayerAchievements(PlayerId playerId) {
        return repository.findByPlayerId(playerId.id()).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<PlayerAchievement> loadPlayerAchievementsByGame(PlayerId playerId, UUID gameId) {
        return repository.findByPlayerIdAndGameId(playerId.id(), gameId).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public PlayerAchievement savePlayerAchievement(PlayerAchievement achievement) {
        if (repository.existsByPlayerIdAndGameIdAndAchievementType(
                achievement.getPlayerId().id(), 
                achievement.getGameId(),
                achievement.getAchievementType())) {
            return achievement;
        }
        
        PlayerAchievementJpaEntity entity = toEntity(achievement);
        repository.save(entity);
        return achievement;
    }
    
    private PlayerAchievement toDomain(PlayerAchievementJpaEntity entity) {
        return new PlayerAchievement(
            new PlayerAchievementId(entity.getId()),
            new PlayerId(entity.getPlayerId()),
            entity.getGameId(),
            entity.getAchievementType(),
            entity.getAchievementDescription(),
            entity.getUnlockedAt()
        );
    }
    
    private PlayerAchievementJpaEntity toEntity(PlayerAchievement achievement) {
        PlayerAchievementJpaEntity entity = new PlayerAchievementJpaEntity();
        entity.setId(achievement.getId().id());
        entity.setPlayerId(achievement.getPlayerId().id());
        entity.setGameId(achievement.getGameId());
        entity.setAchievementType(achievement.getAchievementType());
        entity.setAchievementDescription(achievement.getAchievementDescription());
        entity.setUnlockedAt(achievement.getUnlockedAt());
        return entity;
    }
}