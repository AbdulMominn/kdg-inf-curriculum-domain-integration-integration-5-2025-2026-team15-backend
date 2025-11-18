package com.banditgames.platform.players.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
public class PlayerAchievement {
    private PlayerId playerId;
    private UUID gameId;
    private UUID achievementId;
    private Instant unlockedAt;

    private PlayerAchievement(PlayerId playerId, UUID gameId, UUID achievementId) {
        this.gameId = gameId;
        this.playerId = playerId;
        this.achievementId = achievementId;
        this.unlockedAt = Instant.now();
    }

    public static PlayerAchievement unlock(PlayerId playerId, UUID gameId, UUID achievementId) {
        return new PlayerAchievement(playerId, gameId, achievementId);
    }
}