package com.banditgames.platform.backend.players.domain;

import com.banditgames.platform.players.domain.PlayerStats;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class PlayerStatsTest {
    @Test
    void initialShouldCreateZeroStats() {
        PlayerStats stats = PlayerStats.initial();

        assertEquals(0, stats.getGamesPlayed());
        assertEquals(0, stats.getWins());
        assertEquals(0, stats.getLosses());
        assertEquals(0, stats.getDraws());
    }

    @Test
    void recordGameShouldIncreaseWins() {
        PlayerStats stats = new PlayerStats(0, 0, 0, 0);

        PlayerStats updated = stats.recordGame(true, false);

        assertEquals(1, updated.getGamesPlayed());
        assertEquals(1, updated.getWins());
        assertEquals(0, updated.getLosses());
        assertEquals(0, updated.getDraws());
    }

    @Test
    void recordGameShouldIncreaseDraws() {
        PlayerStats stats = new PlayerStats(0, 0, 0, 0);

        PlayerStats updated = stats.recordGame(false, true);

        assertEquals(1, updated.getGamesPlayed());
        assertEquals(0, updated.getWins());
        assertEquals(0, updated.getLosses());
        assertEquals(1, updated.getDraws());
    }

    @Test
    void recordGameShouldIncreaseLosses() {
        PlayerStats stats = new PlayerStats(0, 0, 0, 0);

        PlayerStats updated = stats.recordGame(false, false);

        assertEquals(1, updated.getGamesPlayed());
        assertEquals(0, updated.getWins());
        assertEquals(1, updated.getLosses());
        assertEquals(0, updated.getDraws());
    }

    @Test
    void winRateShouldBeCorrect() {
        PlayerStats stats = new PlayerStats(5, 3, 1, 1);

        assertEquals(0.6, stats.getWinRate(), 0.0001);
    }
}
