package com.banditgames.platform.lobby.adapter.out;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "lobbies")
@Getter
@Setter
public class LobbyJpaEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false)
    private UUID gameId;
    
    @Column(nullable = false)
    private UUID hostPlayerId;
    
    @Column(nullable = false, length = 20)
    private String status;
    
    @Column(nullable = false)
    private boolean isPublic;
    
    @Column(length = 255)
    private String passwordHash;
    
    @Column(nullable = false)
    private int maxPlayers;
    
    @Column(nullable = false)
    private boolean aiOpponentEnabled;
    
    @Column(length = 20)
    private String aiDifficulty;
    
    @Column(nullable = false)
    private Instant createdAt;
    
    @Column(nullable = false)
    private Instant expiresAt;
    
    @Column(length = 255)
    private String gameSessionId;
    
    @OneToMany(mappedBy = "lobby", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<LobbyParticipantJpaEntity> participants = new ArrayList<>();
    
    public LobbyJpaEntity() {
    }
}
