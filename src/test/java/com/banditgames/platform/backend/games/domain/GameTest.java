package com.banditgames.platform.backend.games.domain;

import com.banditgames.platform.games.domain.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class GameTest {

    @Test
    void updateDetailsShouldUpdateFieldsAndTimestamp() throws InterruptedException {
        GameId id = new GameId();
        GameConfiguration configuration = mock(GameConfiguration.class);
        Game game = new Game(id, "Old name", "author", "rules", "old description", "old.png", List.of(), Set.of(), 30, Genre.ACTION, configuration);

        Instant before = game.getUpdatedAt();
        Thread.sleep(100);

        game.updateDetails("New name", "author", "rules", "new description", "new.png", Genre.STRATEGY, 30);

        assertEquals("New name", game.getName());
        assertEquals("new description", game.getDescription());
        assertEquals("new.png", game.getThumbnailUrl());
        assertEquals(Genre.STRATEGY, game.getGenre());
        assertTrue(game.getUpdatedAt().isAfter(before));
    }

    @Test
    void updateDetailsShouldThrowWhenNameIsInvalid() {
        Game game = new Game(new GameId(), "old", "author", "rules", "description", "picture.png", List.of(), Set.of(), 30, Genre.ACTION, mock(GameConfiguration.class));

        assertThrows(IllegalArgumentException.class,
                () -> game.updateDetails(null, "author", "rules", "description", "picture.png", Genre.ACTION, 30));

        assertThrows(IllegalArgumentException.class,
                () -> game.updateDetails("   ", "author", "rules", "description", "picture.png", Genre.ACTION, 30));
    }

    @Test
    void addAchievementShouldAddAndUpdateTimestamp() throws InterruptedException {
        Game game = new Game(new GameId(), "game", "author", "rules", "desc", "picture.png", List.of(), Set.of(), 30, Genre.ACTION, mock(GameConfiguration.class));
        Achievement achievement = new Achievement(
                new AchievementId(),
                "Win",
                "Win once",
                "",
                5
        );

        Instant before = game.getUpdatedAt();
        Thread.sleep(100);

        game.addAchievement(achievement);

        assertTrue(game.getAchievements().contains(achievement));
        assertTrue(game.getUpdatedAt().isAfter(before));
    }

    @Test
    void addAchievementShouldThrowWhenNull() {
        Game game = new Game(new GameId(), "game", "author", "rules", "description", "picture.png", List.of(), Set.of(), 30, Genre.ACTION, mock(GameConfiguration.class));

        assertThrows(IllegalArgumentException.class,
                () -> game.addAchievement(null));
    }

    @Test
    void removeAchievementShouldRemoveMatchingAchievementAndUpdateTimestamp() throws InterruptedException {
        GameId id = new GameId();
        GameConfiguration configuration = mock(GameConfiguration.class);

        AchievementId achievementId = new AchievementId();
        Achievement achievement = new Achievement(
                achievementId,
                "Win",
                "Win once",
                "",
                5
        );

        List<Achievement> achievements = new ArrayList<>();
        achievements.add(achievement);

        Game game = new Game(id, "game", "author", "rules", "desc", "picture.png", List.of(), Set.of(), 30, Genre.ACTION, achievements, configuration, true, Instant.now(), Instant.now());

        Instant before = game.getUpdatedAt();
        Thread.sleep(100);

        game.removeAchievement(achievementId);

        assertTrue(game.getAchievements().isEmpty());
        assertFalse(game.getAchievements().contains(achievement));
        assertTrue(game.getUpdatedAt().isAfter(before));
    }

    @Test
    void updateConfigurationShouldReplaceConfigurationAndUpdateTimestamp() throws InterruptedException {
        Game game = new Game(new GameId(), "game", "author", "rules", "desc", "picture.png", List.of(), Set.of(), 30, Genre.ACTION, mock(GameConfiguration.class));
        GameConfiguration configuration = mock(GameConfiguration.class);

        Instant before = game.getUpdatedAt();
        Thread.sleep(100);

        game.updateConfiguration(configuration);

        assertTrue(game.getUpdatedAt().isAfter(before));
        assertSame(configuration, game.getConfiguration());
    }

    @Test
    void activateShouldSetActiveTrueAndUpdateTimestamp() throws InterruptedException {
        Game game = new Game(
                new GameId(),
                "game", "author", "rules", "desc", "picture.png", List.of(), Set.of(), 30, Genre.ACTION, new ArrayList<>(), mock(GameConfiguration.class), false, Instant.now(), Instant.now());
        Instant before = game.getUpdatedAt();
        Thread.sleep(100);

        game.activate();

        assertTrue(game.getUpdatedAt().isAfter(before));
        assertTrue(game.isActive());
    }

    @Test
    void deactivateShouldSetActiveFalseAndUpdateTimestamp() throws InterruptedException {
        Game game = new Game(new GameId(), "game", "author", "rules", "desc", "picture.png", List.of(), Set.of(), 30, Genre.ACTION, mock(GameConfiguration.class));

        Instant before = game.getUpdatedAt();
        Thread.sleep(100);

        game.deactivate();

        assertFalse(game.isActive());
        assertTrue(game.getUpdatedAt().isAfter(before));
    }

    @Test
    void getTotalAchievementPointsShouldSumPoints() {
        GameId id = new GameId();
        GameConfiguration configuration = mock(GameConfiguration.class);

        Achievement a1 = new Achievement(new AchievementId(), "A1", "Desc", "", 10);
        Achievement a2 = new Achievement(new AchievementId(), "A2", "Desc", "", 5);

        List<Achievement> achievements = new ArrayList<>();
        achievements.add(a1);
        achievements.add(a2);

        Game game = new Game(
                id,
                "game",
                "author",
                "rules",
                "desc",
                "picture.png",
                List.of(),
                Set.of(),
                30,
                Genre.ACTION,
                achievements,
                configuration,
                true,
                Instant.now(),
                Instant.now()
        );

        assertEquals(15, game.getTotalAchievementPoints());
    }



}


