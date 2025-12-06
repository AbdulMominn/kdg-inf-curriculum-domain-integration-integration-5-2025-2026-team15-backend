package com.banditgames.platform.lobby.adapter.out;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "lobby_participants")
@Getter
@Setter
public class LobbyParticipantJpaEntity {
    
    @Id
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    private LobbyJpaEntity lobby;
    
    @Column(nullable = false)
    private UUID playerId;
    
    @Column(nullable = false, length = 255)
    private String displayName;
    
    @Column(nullable = false)
    private boolean isReady;
    
    @Column(length = 50)
    private String teamAssignment;
    
    @Column(nullable = false)
    private Instant joinedAt;
    
    public LobbyParticipantJpaEntity() {
    }
}
