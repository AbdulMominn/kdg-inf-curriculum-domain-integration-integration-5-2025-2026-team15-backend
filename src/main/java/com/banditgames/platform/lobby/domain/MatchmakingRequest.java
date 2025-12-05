package com.banditgames.platform.lobby.domain;

import com.banditgames.platform.common.domain.SkillLevel;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.lobby.domain.exceptions.InvalidMatchmakingStateException;
import com.banditgames.platform.players.domain.PlayerId;
import lombok.Getter;

import java.time.Instant;

@Getter
public class MatchmakingRequest {
    private final MatchmakingRequestId id;
    private final PlayerId playerId;
    private final GameId gameId;
    private final SkillLevel preferredSkillLevel;
    private final Instant createdAt;
    private final Instant expiresAt;
    private MatchmakingStatus status;
    private LobbyId matchedLobbyId;
    
    private MatchmakingRequest(MatchmakingRequestId id, PlayerId playerId, GameId gameId,
                               SkillLevel preferredSkillLevel, Instant createdAt, Instant expiresAt) {
        this.id = id;
        this.playerId = playerId;
        this.gameId = gameId;
        this.preferredSkillLevel = preferredSkillLevel;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = MatchmakingStatus.PENDING;
        this.matchedLobbyId = null;
    }
    
    // Factory method for creating a new matchmaking request
    public static MatchmakingRequest create(PlayerId playerId, GameId gameId,
                                           SkillLevel preferredSkillLevel, int timeoutMinutes) {
        MatchmakingRequestId id = new MatchmakingRequestId();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(timeoutMinutes * 60L);
        
        return new MatchmakingRequest(id, playerId, gameId, preferredSkillLevel, now, expiresAt);
    }
    
    // Reconstitution constructor for loading from persistence
    public MatchmakingRequest(MatchmakingRequestId id, PlayerId playerId, GameId gameId,
                             SkillLevel preferredSkillLevel, MatchmakingStatus status,
                             LobbyId matchedLobbyId, Instant createdAt, Instant expiresAt) {
        this.id = id;
        this.playerId = playerId;
        this.gameId = gameId;
        this.preferredSkillLevel = preferredSkillLevel;
        this.status = status;
        this.matchedLobbyId = matchedLobbyId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }
    
    public void markAsMatched(LobbyId lobbyId) {
        if (status != MatchmakingStatus.PENDING) {
            throw new InvalidMatchmakingStateException(
                "Cannot match request that is not pending. Current status: " + status);
        }
        this.status = MatchmakingStatus.MATCHED;
        this.matchedLobbyId = lobbyId;
    }
    
    public void cancel() {
        if (status == MatchmakingStatus.MATCHED) {
            throw new InvalidMatchmakingStateException(
                "Cannot cancel request that is already matched");
        }
        if (status != MatchmakingStatus.PENDING) {
            throw new InvalidMatchmakingStateException(
                "Cannot cancel request that is not pending. Current status: " + status);
        }
        this.status = MatchmakingStatus.CANCELLED;
    }
    
    public void expire() {
        if (status == MatchmakingStatus.PENDING) {
            this.status = MatchmakingStatus.EXPIRED;
        }
    }
    
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt) || status == MatchmakingStatus.EXPIRED;
    }
    
    public boolean isCompatibleWith(MatchmakingRequest other) {
        // Must be for the same game
        if (!this.gameId.equals(other.gameId)) {
            return false;
        }
        
        // Cannot match with self
        if (this.playerId.equals(other.playerId)) {
            return false;
        }
        
        // Both must be pending
        if (this.status != MatchmakingStatus.PENDING || other.status != MatchmakingStatus.PENDING) {
            return false;
        }
        
        // Skill level compatibility - allow one level difference
        if (this.preferredSkillLevel != null && other.preferredSkillLevel != null) {
            int skillDiff = Math.abs(
                this.preferredSkillLevel.ordinal() - other.preferredSkillLevel.ordinal()
            );
            return skillDiff <= 1;
        }
        
        return true;
    }
}
