package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.Genre;

public record RegisterGameNameCommand(
    String name,
    String backendUrl,
    Genre genre
) {
}
