package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.Genre;

import java.util.List;
import java.util.Set;

public record CreateGameCommand(
    String name,
    String author,
    String rules,
    String description,
    String thumbnailUrl,
    List<String> images,
    Set<String> tags,
    int estimatedPlaytimeMinutes,
    Genre genre,
    String gameUrl,
    int minPlayers,
    int maxPlayers,
    int estimatedPlayTime
) {
}