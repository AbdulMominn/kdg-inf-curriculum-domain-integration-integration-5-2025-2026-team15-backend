package com.banditgames.platform.players.adapter.in.mapper;

import com.banditgames.platform.players.adapter.in.dto.PlayerAchievementDto;
import com.banditgames.platform.players.adapter.in.dto.PlayerDto;
import com.banditgames.platform.players.adapter.in.dto.PlayerSettingsDto;
import com.banditgames.platform.players.adapter.in.dto.PlayerStatsDto;
import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerAchievement;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlayerDtoMapper {

    public PlayerDto toDto(Player player) {
        return new PlayerDto(
            player.getId().id().toString(),
            player.getUsername(),
            player.getDisplayName(),
            player.getAvatarUrl(),
            player.getBio(),
            player.getEmail(),
            toStatsDto(player),
            toSettingsDto(player),
            toAchievementDtos(player.getAchievements()),
            player.getTotalAchievementPoints(),
            player.getCreatedAt(),
            player.getLastSeen()
        );
    }

    private PlayerStatsDto toStatsDto(Player player) {
        return new PlayerStatsDto(
            player.getStats().getGamesPlayed(),
            player.getStats().getWins(),
            player.getStats().getLosses(),
            player.getStats().getDraws(),
            player.getStats().getWinRate()
        );
    }

    private PlayerSettingsDto toSettingsDto(Player player) {
        return new PlayerSettingsDto(
            player.getSettings().getPreferredSkillLevel().name(),
            player.getSettings().isNotificationsEnabled(),
            player.getSettings().isFriendRequestsEnabled(),
            player.getSettings().getFavoriteGames()
        );
    }

    private List<PlayerAchievementDto> toAchievementDtos(List<PlayerAchievement> achievements) {
        return achievements.stream()
            .map(this::toAchievementDto)
            .toList();
    }

    private PlayerAchievementDto toAchievementDto(PlayerAchievement achievement) {
        return new PlayerAchievementDto(
            achievement.getId().id().toString(),
            achievement.getGameId().toString(),
            achievement.getAchievementType(),
            achievement.getAchievementDescription(),
            achievement.getUnlockedAt()
        );
    }
}