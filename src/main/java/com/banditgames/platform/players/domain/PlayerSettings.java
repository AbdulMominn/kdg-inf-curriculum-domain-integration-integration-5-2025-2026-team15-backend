package com.banditgames.platform.players.domain;
import com.banditgames.platform.common.domain.SkillLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class PlayerSettings {
    private SkillLevel preferredSkillLevel;
    private boolean notificationsEnabled;
    private boolean friendRequestsEnabled;
    private Set<UUID> favoriteGames;

    public static PlayerSettings defaults() {
        return new PlayerSettings(
            SkillLevel.INTERMEDIATE,
            true,
            true,
            new HashSet<>()
        );
    }

    public PlayerSettings(boolean notificationsEnabled, boolean friendRequestsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
        this.friendRequestsEnabled = friendRequestsEnabled;
    }

    public PlayerSettings withPreferredSkillLevel(SkillLevel skillLevel) {
        return new PlayerSettings(skillLevel, notificationsEnabled, friendRequestsEnabled, favoriteGames);
    }

    public PlayerSettings withNotifications(boolean enabled) {
        return new PlayerSettings(preferredSkillLevel, enabled, friendRequestsEnabled, favoriteGames);
    }

    public PlayerSettings withFriendRequests(boolean enabled) {
        return new PlayerSettings(preferredSkillLevel, notificationsEnabled, enabled, favoriteGames);
    }

    public PlayerSettings addFavoriteGame(UUID gameId) {
        Set<UUID> newFavorites = new HashSet<>(favoriteGames);
        newFavorites.add(gameId);
        return new PlayerSettings(preferredSkillLevel, notificationsEnabled, friendRequestsEnabled, newFavorites);
    }

    public PlayerSettings removeFavoriteGame(UUID gameId) {
        Set<UUID> newFavorites = new HashSet<>(favoriteGames);
        newFavorites.remove(gameId);
        return new PlayerSettings(preferredSkillLevel, notificationsEnabled, friendRequestsEnabled, newFavorites);
    }
}