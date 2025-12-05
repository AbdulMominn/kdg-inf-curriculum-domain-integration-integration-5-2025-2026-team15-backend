package com.banditgames.platform.players.port.out;

import com.banditgames.platform.players.domain.PlayerAchievement;

public interface SavePlayerAchievementPort {
    PlayerAchievement savePlayerAchievement(PlayerAchievement achievement);
}