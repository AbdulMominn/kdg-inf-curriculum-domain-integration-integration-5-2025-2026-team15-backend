package com.banditgames.platform.players.adapter.out;

import com.banditgames.platform.common.domain.SkillLevel;
import com.banditgames.platform.players.domain.*;
import com.banditgames.platform.players.port.out.LoadPlayerAchievementPort;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import com.banditgames.platform.players.port.out.SavePlayerPort;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PlayerJpaAdapter implements LoadPlayerPort, SavePlayerPort {
    
    private final PlayerJpaRepository playerRepository;
    private final LoadPlayerAchievementPort loadPlayerAchievementPort;
    
    public PlayerJpaAdapter(PlayerJpaRepository playerRepository,
                           LoadPlayerAchievementPort loadPlayerAchievementPort) {
        this.playerRepository = playerRepository;
        this.loadPlayerAchievementPort = loadPlayerAchievementPort;
    }
    
    @Override
    public Optional<Player> loadPlayer(PlayerId playerId) {
        return playerRepository.findById(playerId.id())
            .map(entity -> toDomain(entity, playerId));
    }
    
    @Override
    public Optional<Player> loadPlayerByUsername(String username) {
        return playerRepository.findByUsername(username)
            .map(entity -> toDomain(entity, new PlayerId(entity.getId())));
    }
    
    @Override
    public Optional<Player> loadPlayerByEmail(String email) {
        return playerRepository.findByEmail(email)
            .map(entity -> toDomain(entity, new PlayerId(entity.getId())));
    }
    
    @Override
    public List<Player> loadAllPlayers() {
        return playerRepository.findAll().stream()
            .map(entity -> toDomain(entity, new PlayerId(entity.getId())))
            .collect(Collectors.toList());
    }
    
    @Override
    public Player savePlayer(Player player) {
        PlayerJpaEntity entity = playerRepository.findById(player.getId().id())
            .orElseGet(PlayerJpaEntity::new);
        
        toEntity(player, entity);
        playerRepository.save(entity);
        return player;
    }
    
    private Player toDomain(PlayerJpaEntity entity, PlayerId playerId) {
        PlayerStats stats = new PlayerStats(
            entity.getGamesPlayed(),
            entity.getWins(),
            entity.getLosses(),
            entity.getDraws()
        );
        
        PlayerSettings settings = new PlayerSettings(
            SkillLevel.BEGINNER,
            entity.isNotificationsEnabled(),
            entity.isFriendRequestsEnabled(), entity.getFavoriteGames() != null ? new HashSet<>(entity.getFavoriteGames()) : new HashSet<>()
        );
        
        List<PlayerAchievement> achievements = loadPlayerAchievementPort.loadPlayerAchievements(playerId);
        
        return new Player(
            playerId,
            entity.getUsername(),
            entity.getDisplayName(),
            entity.getEmail(),
            entity.getAvatarUrl(),
            entity.getBio(),
            stats,
            settings,
            achievements,
            entity.getCreatedAt(),
            entity.getLastSeen()
        );
    }
    
    private void toEntity(Player player, PlayerJpaEntity entity) {
        entity.setId(player.getId().id());
        entity.setUsername(player.getUsername());
        entity.setDisplayName(player.getDisplayName());
        entity.setEmail(player.getEmail());
        entity.setAvatarUrl(player.getAvatarUrl());
        entity.setBio(player.getBio());
        
        entity.setGamesPlayed(player.getStats().getGamesPlayed());
        entity.setWins(player.getStats().getWins());
        entity.setLosses(player.getStats().getLosses());
        entity.setDraws(player.getStats().getDraws());

        entity.setPreferredSkillLevel(
                player.getSettings().getPreferredSkillLevel() != null
                        ? player.getSettings().getPreferredSkillLevel()
                        : SkillLevel.BEGINNER
        );
        entity.setNotificationsEnabled(player.getSettings().isNotificationsEnabled());
        entity.setFriendRequestsEnabled(player.getSettings().isFriendRequestsEnabled());
        entity.setFavoriteGames(
                player.getSettings().getFavoriteGames() != null
                        ? new HashSet<>(player.getSettings().getFavoriteGames())
                        : new HashSet<>()
        );
        entity.setCreatedAt(player.getCreatedAt());
        entity.setLastSeen(player.getLastSeen());
    }
}