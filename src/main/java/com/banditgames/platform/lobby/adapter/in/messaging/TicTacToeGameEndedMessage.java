package com.banditgames.platform.lobby.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Message received when Tic-Tac-Toe game ends.
 * Contains game result, winner information, and achievements unlocked.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TicTacToeGameEndedMessage(
    String game_id,
    String result,
    UUID winner_player_id,
    String winner_player_name,
    UUID loser_player_id,
    String loser_player_name,
    List<AchievementUnlocked> achievements,
    String message_type,
    Instant timestamp
) {
    public record AchievementUnlocked(
        UUID player_id,
        String player_name,
        String achievement_type,
        String achievement_description
    ) {}
}
