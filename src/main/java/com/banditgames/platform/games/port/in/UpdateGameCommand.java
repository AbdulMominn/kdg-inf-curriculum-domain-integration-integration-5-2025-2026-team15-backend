package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.domain.Genre;

public record UpdateGameCommand(
    GameId gameId,
    String name,
    String author,
    String rules,
    String description,
    String thumbnailUrl,
    Genre genre,
    int estimatedPlaytimeMinutes
) {
}