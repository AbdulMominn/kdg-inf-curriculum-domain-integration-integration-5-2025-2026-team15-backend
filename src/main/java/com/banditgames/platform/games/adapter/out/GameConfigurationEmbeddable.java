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
    
    @Column(nullable = false)
    private String gameUrl;
    
    @Column(nullable = false)
    private int minPlayers;
    
    @Column(nullable = false)
    private int maxPlayers;
    
    @Column(nullable = false)
    private int estimatedPlayTime;
}