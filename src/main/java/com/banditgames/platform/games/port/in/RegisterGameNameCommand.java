package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.Genre;
import java.util.List;

public record RegisterGameNameCommand(
    String name,
    String backendUrl,
    Genre genre,
    String author,
    List<String> images,
    Integer minPlayers,
    Integer maxPlayers,
    Integer estimatedPlaytimeMinutes,
    String rules,
    String description
) {
} 
