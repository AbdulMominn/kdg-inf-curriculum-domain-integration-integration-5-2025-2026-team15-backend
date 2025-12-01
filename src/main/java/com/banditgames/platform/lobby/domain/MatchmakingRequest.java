package com.banditgames.platform.lobby.domain;

import com.banditgames.platform.players.domain.SkillLevel;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class MatchmakingRequest {
    private static final Duration DEFAULT_TIMEOUT = Duration.ofMinutes(5);

    private final UUID id;
    private final UUID playerId;
    private final UUID gameId;
    private final SkillLevel preferredSkillLevel;
    private final Instant createdAt;
    private final Instant expiresAt;
    private MatchmakingStatus status;
    private UUID matchedLobbyId;

    private MatchmakingRequest(UUID playerId, UUID gameId, SkillLevel preferredSkillLevel, Duration timeout) {
        this.id = UUID.randomUUID();
        this.playerId = playerId;
        this.gameId = gameId;
        this.preferredSkillLevel = preferredSkillLevel;
        this.createdAt = Instant.now();
        this.expiresAt = createdAt.plus(timeout);
        this.status = MatchmakingStatus.PENDING;
    }

    public MatchmakingRequest(UUID id, UUID playerId, UUID gameId, SkillLevel preferredSkillLevel,
                              Instant createdAt, Instant expiresAt, MatchmakingStatus status, UUID matchedLobbyId) {
        this.id = id;
        this.playerId = playerId;
        this.gameId = gameId;
        this.preferredSkillLevel = preferredSkillLevel;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = status;
        this.matchedLobbyId = matchedLobbyId;
    }

    public static MatchmakingRequest create(UUID playerId, UUID gameId, SkillLevel preferredSkillLevel) {
        return new MatchmakingRequest(playerId, gameId, preferredSkillLevel, DEFAULT_TIMEOUT);
    }

    public static MatchmakingRequest createWithTimeout(UUID playerId, UUID gameId, 
                                                        SkillLevel preferredSkillLevel, Duration timeout) {
        return new MatchmakingRequest(playerId, gameId, preferredSkillLevel, timeout);
    }

    public void markMatched(UUID lobbyId) {
        this.status = MatchmakingStatus.MATCHED;
        this.matchedLobbyId = lobbyId;
    }

    public void cancel() {
        this.status = MatchmakingStatus.CANCELED;
    }

    public void expire() {
        this.status = MatchmakingStatus.EXPIRED;
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt) || status == MatchmakingStatus.EXPIRED;
    }

    public boolean isPending() {
        return status == MatchmakingStatus.PENDING && !isExpired();
    }

    public boolean isCompatibleWith(MatchmakingRequest other) {
        if (!this.gameId.equals(other.gameId)) {
            return false;
        }
        if (this.playerId.equals(other.playerId)) {
            return false;
        }
        // Allow matching within one skill level difference
        int skillDiff = Math.abs(this.preferredSkillLevel.ordinal() - other.preferredSkillLevel.ordinal());
        return skillDiff <= 1;
    }
}