package com.banditgames.platform.players.adapter.in.mapper;

import com.banditgames.platform.players.adapter.in.dto.PlayerDto;
import com.banditgames.platform.players.adapter.in.dto.PlayerSettingsDto;
import com.banditgames.platform.players.adapter.in.dto.PlayerStatsDto;
import com.banditgames.platform.players.domain.Player;
import org.springframework.stereotype.Component;

@Component
public class PlayerDtoMapper {

    public PlayerDto toDto(Player player) {
        return new PlayerDto(
            player.getId().id().toString(),
            player.getUsername(),
            player.getDisplayName(),
            player.getEmail(),
            toStatsDto(player),
            toSettingsDto(player),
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
}