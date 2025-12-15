package com.banditgames.platform.players.adapter.out;

import com.banditgames.platform.common.domain.SkillLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "players")
@Getter
@Setter
public class PlayerJpaEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private String avatarUrl;

    @Column(nullable = false)
    private String bio;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private int gamesPlayed = 0;
    
    @Column(nullable = false)
    private int wins = 0;
    
    @Column(nullable = false)
    private int losses = 0;
    
    @Column(nullable = false)
    private int draws = 0;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private SkillLevel preferredSkillLevel = SkillLevel.INTERMEDIATE;
    
    @Column(nullable = false)
    private boolean notificationsEnabled = true;
    
    @Column(nullable = false)
    private boolean friendRequestsEnabled = true;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "player_favorite_games", joinColumns = @JoinColumn(name = "player_id"))
    @Column(name = "game_id")
    private Set<UUID> favoriteGames = new HashSet<>();
    
    @Column(nullable = false)
    private Instant createdAt;
    
    @Column(nullable = false)
    private Instant lastSeen;
}