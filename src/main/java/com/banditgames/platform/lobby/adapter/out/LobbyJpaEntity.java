package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.AiDifficulty;
import com.banditgames.platform.lobby.domain.LobbyStatus;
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

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(name = "host_player_id", nullable = false)
    private UUID hostPlayerId;

    @Column(name = "max_players", nullable = false)
    private int maxPlayers;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LobbyStatus status;

    @Column(name = "is_public", nullable = false)
    private boolean isPublic;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "allow_spectators", nullable = false)
    private boolean allowSpectators;

    @Column(name = "use_ai_opponent", nullable = false)
    private boolean useAiOpponent;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_difficulty")
    private AiDifficulty aiDifficulty;

    @Column(name = "external_game_id")
    private String externalGameId;

    @Column(name = "external_game_url")
    private String externalGameUrl;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "winning_player_id")
    private UUID winningPlayerId;

    @OneToMany(mappedBy = "lobby", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<LobbyParticipantJpaEntity> participants = new ArrayList<>();
}