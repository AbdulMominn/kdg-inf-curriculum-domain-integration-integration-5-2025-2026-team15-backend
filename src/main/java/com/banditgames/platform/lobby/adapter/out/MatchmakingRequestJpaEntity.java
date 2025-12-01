package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.MatchmakingStatus;
import com.banditgames.platform.players.domain.SkillLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "matchmaking_requests")
@Getter
@Setter
public class MatchmakingRequestJpaEntity {

    @Id
    private UUID id;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_skill_level", nullable = false)
    private SkillLevel preferredSkillLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchmakingStatus status;

    @Column(name = "matched_lobby_id")
    private UUID matchedLobbyId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
}