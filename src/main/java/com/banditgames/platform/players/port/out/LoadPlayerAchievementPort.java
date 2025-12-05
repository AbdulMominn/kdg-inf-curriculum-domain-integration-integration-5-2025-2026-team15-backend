package com.banditgames.platform.players.port.out;

import com.banditgames.platform.players.domain.PlayerAchievement;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.List;

public interface LoadPlayerAchievementPort {
    List<PlayerAchievement> loadPlayerAchievements(PlayerId playerId);
}