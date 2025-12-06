package com.banditgames.platform.games.adapter.out;

import com.banditgames.platform.games.domain.Genre;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "games")
@Getter
@Setter
public class GameJpaEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    private String author;
    
    @Column(columnDefinition = "TEXT")
    private String rules;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    
    private String thumbnailUrl;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "game_images", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "image_url")
    private List<String> images = new ArrayList<>();
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "game_tags", joinColumns = @JoinColumn(name = "game_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();
    
    @Column(nullable = false)
    private int estimatedPlaytimeMinutes;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Genre genre;
    
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "game_id")
    private List<AchievementJpaEntity> achievements = new ArrayList<>();
    
    @Embedded
    private GameConfigurationEmbeddable configuration;
    
    @Column(nullable = false)
    private boolean active = true;
    
    @Column(nullable = false)
    private Instant createdAt;
    
    @Column(nullable = false)
    private Instant updatedAt;
}