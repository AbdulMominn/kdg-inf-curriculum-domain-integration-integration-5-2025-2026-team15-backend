package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.GameResult;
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

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "team_assignment")
    private String teamAssignment;

    @Column(name = "is_host", nullable = false)
    private boolean isHost;

    @Column(nullable = false)
    private boolean ready;

    @Enumerated(EnumType.STRING)
    private GameResult result;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;
}