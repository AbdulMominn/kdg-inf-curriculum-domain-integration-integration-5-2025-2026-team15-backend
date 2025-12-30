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
    List<List<String>> board,
    String winner,
    UUID winner_id,
    UUID loser_id,
    UUID main_player_id,
    UUID challenger_player_id,
    boolean tie,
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
