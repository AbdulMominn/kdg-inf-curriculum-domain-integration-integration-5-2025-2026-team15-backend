package com.banditgames.platform.backend.players.domain;

import com.banditgames.platform.players.domain.PlayerAchievement;
import com.banditgames.platform.players.domain.PlayerId;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class PlayerAchievementTest {

    @Test
    void unlockShouldCreateAchievementWithCorrectIds(){
        PlayerId playerId = new PlayerId();
        UUID gameId = UUID.randomUUID();
        String achievementType = "FIRST_WIN";
        String achievementDescription = "Won your first game";

        PlayerAchievement achievement = PlayerAchievement.unlock(playerId, gameId, achievementType, achievementDescription);

        assertEquals(playerId, achievement.getPlayerId());
        assertEquals(gameId, achievement.getGameId());
        assertEquals(achievementType, achievement.getAchievementType());
        assertEquals(achievementDescription, achievement.getAchievementDescription());
        assertNotNull(achievement.getUnlockedAt());
    }
}
