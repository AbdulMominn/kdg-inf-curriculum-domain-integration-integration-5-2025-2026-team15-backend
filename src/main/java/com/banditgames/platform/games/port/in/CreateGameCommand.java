package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.domain.Genre;

public record CreateGameCommand(
    String name,
    String description,
    String thumbnailUrl,
    Genre genre,
    String gameUrl,
    int minPlayers,
    int maxPlayers,
    int estimatedPlayTime
) {
}