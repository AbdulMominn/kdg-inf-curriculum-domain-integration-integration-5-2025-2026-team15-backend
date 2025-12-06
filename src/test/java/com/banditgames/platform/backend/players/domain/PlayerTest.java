package com.banditgames.platform.backend.players.domain;

import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.domain.PlayerSettings;
import com.banditgames.platform.players.domain.PlayerStats;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PlayerTest {

    @Test
    void updateDisplayNameShouldChangeName(){
        Player player = new Player(new PlayerId(), "bandit123", "bandit@example.com");
        player.updateDisplayName("new name");
        assertEquals("new name", player.getDisplayName());
    }

    @Test
    void updateDisplayNameShouldThrowWhenNullOrBlank(){
        Player player = new Player(new PlayerId(), "bandit123", "bandit@example.com");

        assertThrows(IllegalArgumentException.class,
                () -> player.updateDisplayName(null));
        assertThrows(IllegalArgumentException.class,
                () -> player.updateDisplayName(""));
    }

    @Test
    void updateLastSeenShouldUpdateTimestamp() throws InterruptedException {
        Player player = new Player(new PlayerId(), "bandit123", "bandit@example.com");
        Instant before = player.getLastSeen();

        Thread.sleep(100);
        player.updateLastSeen();
        Instant after = player.getLastSeen();

        assertTrue(after.isAfter(before));
    }

    @Test
    void recordGamePlayShouldDelegateToStatsAndUpdateReference() {
        PlayerId id = new PlayerId();
        String username = "bandit123";
        String email = "bandit@example.com";

        PlayerStats existingStats = mock(PlayerStats.class);
        PlayerStats newStats = mock(PlayerStats.class);

        when(existingStats.recordGame(true, false)).thenReturn(newStats);

        PlayerSettings settings = mock(PlayerSettings.class);
        Instant createdAt = Instant.now();
        Instant lastSeen = Instant.now();

        Player player = new Player(id, username, email, username, existingStats, settings, new ArrayList<>(), createdAt, lastSeen);
        player.recordGamePlayed(true, false);

        assertSame(newStats, player.getStats());
    }

    @Test
    void updateSettingsShouldReplaceSettings() {
        Player player = new Player(new PlayerId(), "bandit123", "bandit@example.com");
        PlayerSettings oldSettings = mock(PlayerSettings.class);
        PlayerSettings newSettings = mock(PlayerSettings.class);

        player.updateSettings(newSettings);

        assertSame(newSettings, player.getSettings());
        assertNotSame(oldSettings, player.getSettings());
    }
}

