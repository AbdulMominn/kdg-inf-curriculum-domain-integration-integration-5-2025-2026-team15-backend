package com.banditgames.platform.games.adapter.out;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GameConfigurationEmbeddable {
    
    @Column(columnDefinition = "TEXT")
    private String frontendUrl;
    
    @Column(columnDefinition = "TEXT")
    private String backendUrl;
    
    private int minPlayers;
    
    private int maxPlayers;
    
    private int estimatedPlayTime;
}