package com.banditgames.platform.games.port.out;

import com.banditgames.platform.games.domain.Achievement;
import com.banditgames.platform.games.domain.AchievementId;
import com.banditgames.platform.games.domain.GameId;

import java.util.List;
import java.util.Optional;

public interface LoadAchievementPort {
    Optional<Achievement> loadAchievement(AchievementId achievementId);
    List<Achievement> loadAchievementsByGame(GameId gameId);
}