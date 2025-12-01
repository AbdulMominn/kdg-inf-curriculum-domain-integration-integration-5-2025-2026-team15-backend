package com.banditgames.platform.players.domain;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class PlayerAchievement {
    private PlayerAchievementId id;
    private PlayerId playerId;
    private UUID gameId;
    private String achievementType;
    private String achievementDescription;
    private Instant unlockedAt;

    private PlayerAchievement(PlayerId playerId, UUID gameId, String achievementType,
                              String achievementDescription) {
        this.id = new PlayerAchievementId();
        this.playerId = playerId;
        this.gameId = gameId;
        this.achievementType = achievementType;
        this.achievementDescription = achievementDescription;
        this.unlockedAt = Instant.now();
    }

    public PlayerAchievement(PlayerAchievementId id, PlayerId playerId, UUID gameId, 
                            String achievementType, String achievementDescription,
                            Instant unlockedAt) {
        this.id = id;
        this.playerId = playerId;
        this.gameId = gameId;
        this.achievementType = achievementType;
        this.achievementDescription = achievementDescription;
        this.unlockedAt = unlockedAt;
    }

    public static PlayerAchievement unlock(PlayerId playerId, UUID gameId, 
                                          String achievementType, String achievementDescription) {
        return new PlayerAchievement(playerId, gameId, achievementType, achievementDescription);
    }
}