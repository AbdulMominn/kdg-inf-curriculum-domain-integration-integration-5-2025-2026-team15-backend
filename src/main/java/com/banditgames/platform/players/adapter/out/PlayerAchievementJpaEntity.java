package com.banditgames.platform.players.adapter.out;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "player_achievements", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"player_id", "game_id", "achievement_type"}))
@Getter
@Setter
public class PlayerAchievementJpaEntity {
    
    @Id
    private UUID id;
    
    @Column(name = "player_id", nullable = false)
    private UUID playerId;
    
    @Column(name = "game_id", nullable = false)
    private UUID gameId;
    
    @Column(name = "achievement_type", nullable = false)
    private String achievementType;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String achievementDescription;
    
    @Column(nullable = false)
    private Instant unlockedAt;
}