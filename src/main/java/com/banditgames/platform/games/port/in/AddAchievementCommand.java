package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.GameId;

public record AddAchievementCommand(
    GameId gameId,
    String achievementName,
    String achievementDescription,
    String imageUrl,
    int points
) {
}