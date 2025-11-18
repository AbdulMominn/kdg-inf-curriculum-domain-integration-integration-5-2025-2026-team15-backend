package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.AchievementId;

public interface AddAchievementUseCase {
    AchievementId addAchievement(AddAchievementCommand command);
}