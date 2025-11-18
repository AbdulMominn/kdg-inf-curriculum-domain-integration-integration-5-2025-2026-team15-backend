package com.banditgames.platform.games.adapter.out;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "achievements")
@Getter
@Setter
public class AchievementJpaEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false)
    private String achievementName;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String achievementDescription;
    
    private String imageUrl;
    
    @Column(nullable = false)
    private int points;
    
    @Column(name = "game_id")
    private UUID gameId;
}