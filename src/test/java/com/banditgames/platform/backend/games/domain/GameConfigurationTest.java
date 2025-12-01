package com.banditgames.platform.backend.games.domain;

import com.banditgames.platform.games.domain.GameConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@SpringBootTest
public class GameConfigurationTest {

    @Test
    void updateUrlShouldUpdateGameUrl() {
        GameConfiguration configuration =
        new GameConfiguration("oldUrl", 1, 4, 30);

        configuration.updateUrl("newUrl");

        assertSame("newUrl", configuration.getGameUrl());
    }

    @Test
    void updateGameUrlShouldThrowWhenNullOrBlank() {
        GameConfiguration configuration =
                new GameConfiguration("oldUrl", 1, 4, 30);

        assertThrows(IllegalArgumentException.class, () -> configuration.updateUrl(null));
        assertThrows(IllegalArgumentException.class, () -> configuration.updateUrl(""));
    }

    @Test
    void updatePlayerRangeShouldUpdateValuesWhenValid() {
        GameConfiguration config = new GameConfiguration(
                "https://old-url.com",
                1,
                4,
                30
        );

        config.updatePlayerRange(2, 6);

        assertEquals(2, config.getMinPlayers());
        assertEquals(6, config.getMaxPlayers());
    }

    @Test
    void updatePlayerRangeShouldThrowWhenMinPlayersLessThanOne() {
        GameConfiguration config = new GameConfiguration(
                "https://game.com",
                1,
                4,
                30
        );

        assertThrows(IllegalArgumentException.class,
                () -> config.updatePlayerRange(0, 4));
    }

    @Test
    void updatePlayerRangeShouldThrowWhenMaxPlayersLessThanMin() {
        GameConfiguration config = new GameConfiguration(
                "https://game.com",
                1,
                4,
                30
        );

        assertThrows(IllegalArgumentException.class,
                () -> config.updatePlayerRange(3, 2));
    }


}
