package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.GameId;

import java.util.List;

public record CompleteGameRegistrationCommand(
    GameId gameId,
    String frontendUrl,
    String pictureUrl,
    List<AchievementData> achievements
) {
    public record AchievementData(
        String code,
        String description
    ) {}
}
