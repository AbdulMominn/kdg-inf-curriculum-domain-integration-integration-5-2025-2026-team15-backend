package com.banditgames.platform.backend.games.domain;

import com.banditgames.platform.games.domain.Achievement;
import com.banditgames.platform.games.domain.AchievementId;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class AchievementTest {
    @Test
    void updateDetailsShouldUpdateAchievementDetails() {
        Achievement achievement = new Achievement(new AchievementId(), "Win three times in a row", "You get this achievement when you win three times in a row", "", 5 );

        achievement.updateDetails("3 in a row", "You get this achievement when you win three times in a row", "", 2);

        assertEquals("3 in a row", achievement.getAchievementName());
        assertEquals("You get this achievement when you win three times in a row", achievement.getAchievementDescription());
        assertEquals("", achievement.getImageUrl());
        assertEquals(2, achievement.getPoints());
    }

    @Test
    void updateDetailsShouldThrowWhenNameIsBlank() {
        Achievement achievement = new Achievement(
                new AchievementId(),
                "Win three times in a row",
                "Description",
                "",
                5
        );

        assertThrows(IllegalArgumentException.class, () -> achievement.updateDetails("", "description", "", 3));
    }
}
