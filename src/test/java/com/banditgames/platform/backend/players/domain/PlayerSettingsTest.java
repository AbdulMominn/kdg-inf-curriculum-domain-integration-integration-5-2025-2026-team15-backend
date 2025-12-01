package com.banditgames.platform.backend.players.domain;

import com.banditgames.platform.players.domain.PlayerSettings;
import com.banditgames.platform.players.domain.SkillLevel;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class PlayerSettingsTest {
    @Test
    void defaultsShouldSetCorrectValues() {
        PlayerSettings settings = PlayerSettings.defaults();

        assertEquals(SkillLevel.INTERMEDIATE, settings.getPreferredSkillLevel());
        assertTrue(settings.isNotificationsEnabled());
        assertTrue(settings.isFriendRequestsEnabled());
        assertTrue(settings.getFavoriteGames().isEmpty());
    }

    @Test
    void withPreferredSkillLevelShouldReturnNewSettings() {
        PlayerSettings original = PlayerSettings.defaults();

        PlayerSettings updated = original.withPreferredSkillLevel(SkillLevel.EXPERT);

        assertEquals(SkillLevel.EXPERT, updated.getPreferredSkillLevel());
        assertEquals(original.isNotificationsEnabled(), updated.isNotificationsEnabled());
        assertEquals(original.isFriendRequestsEnabled(), updated.isFriendRequestsEnabled());
        assertEquals(original.getFavoriteGames(), updated.getFavoriteGames());

        assertNotSame(original, updated);
    }

    @Test
    void addFavoriteGameShouldAddGameId() {
        PlayerSettings settings = PlayerSettings.defaults();
        UUID gameId = UUID.randomUUID();

        PlayerSettings updated = settings.addFavoriteGame(gameId);

        assertTrue(updated.getFavoriteGames().contains(gameId));
        assertEquals(1, updated.getFavoriteGames().size());
    }

    @Test
    void removeFavoriteGameShouldRemoveGameId() {
        UUID gameId = UUID.randomUUID();
        PlayerSettings settings = PlayerSettings.defaults().addFavoriteGame(gameId);

        PlayerSettings updated = settings.removeFavoriteGame(gameId);

        assertFalse(updated.getFavoriteGames().contains(gameId));
        assertTrue(updated.getFavoriteGames().isEmpty());
    }
}
