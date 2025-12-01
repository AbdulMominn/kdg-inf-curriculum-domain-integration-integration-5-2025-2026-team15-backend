package com.banditgames.platform.backend.players.domain;

import com.banditgames.platform.players.domain.PlayerAchievement;
import com.banditgames.platform.players.domain.PlayerId;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class PlayerAchievementTest {

    @Test
    void unlockShouldCreateAchievementWithCorrectIds(){
        PlayerId playerId = new PlayerId();
        UUID gameId = UUID.randomUUID();
        UUID achievementId = UUID.randomUUID();

        PlayerAchievement achievement = PlayerAchievement.unlock(playerId, gameId, achievementId);

        assertEquals(playerId, achievement.getPlayerId());
        assertEquals(gameId, achievement.getGameId());
        assertEquals(achievementId, achievement.getAchievementId());
        assertNotNull(achievement.getUnlockedAt());
    }
}
