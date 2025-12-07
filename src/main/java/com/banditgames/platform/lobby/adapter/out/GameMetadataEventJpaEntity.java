package com.banditgames.platform.lobby.adapter.out;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "game_metadata_events")
@Getter
@Setter
public class GameMetadataEventJpaEntity {
    
    @Id
    private UUID uuid;
    
    @Column(nullable = false)
    private Instant eventPit;
    
    @Column(nullable = false, length = 50)
    private String eventType;
    
    @Column(nullable = false)
    private UUID gameId;
    
    @Column(nullable = false)
    private String gameName;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String frontendUrl;
    
    @Column(columnDefinition = "TEXT")
    private String backendUrl;
    
    @Column(nullable = false)
    private int minPlayers;
    
    @Column(nullable = false)
    private int maxPlayers;
    
    @Column(nullable = false)
    private boolean isActive;
    
    @Column(length = 50)
    private String playerFieldMappingStrategy;
    
    public GameMetadataEventJpaEntity() {
    }
    
    public GameMetadataEventJpaEntity(UUID uuid, Instant eventPit, String eventType,
                                     UUID gameId, String gameName, String frontendUrl,
                                     String backendUrl, int minPlayers, int maxPlayers, boolean isActive,
                                     String playerFieldMappingStrategy) {
        this.uuid = uuid;
        this.eventPit = eventPit;
        this.eventType = eventType;
        this.gameId = gameId;
        this.gameName = gameName;
        this.frontendUrl = frontendUrl;
        this.backendUrl = backendUrl;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.isActive = isActive;
        this.playerFieldMappingStrategy = playerFieldMappingStrategy;
    }
}
