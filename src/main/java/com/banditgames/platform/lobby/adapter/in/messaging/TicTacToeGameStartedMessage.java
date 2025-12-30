package com.banditgames.platform.lobby.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

/**
 * Message received when Tic-Tac-Toe game service starts a game session.
 * Contains personalized game URLs for each player.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TicTacToeGameStartedMessage(
    String game_id,
    String url_x,
    String url_o,
    String message_type,
    Instant timestamp
) {}
