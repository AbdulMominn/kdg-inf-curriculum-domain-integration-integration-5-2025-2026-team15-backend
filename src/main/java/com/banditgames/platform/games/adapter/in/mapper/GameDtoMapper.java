package com.banditgames.platform.games.adapter.in.mapper;

import com.banditgames.platform.games.adapter.in.dto.AchievementDto;
import com.banditgames.platform.games.adapter.in.dto.GameConfigurationDto;
import com.banditgames.platform.games.adapter.in.dto.GameDto;
import com.banditgames.platform.games.domain.Achievement;
import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameConfiguration;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameDtoMapper {

    public GameDto toDto(Game game) {
        return new GameDto(
            game.getId().id().toString(),
            game.getName(),
            game.getAuthor(),
            game.getRules(),
            game.getDescription(),
            game.getThumbnailUrl(),
            game.getImages(),
            game.getTags(),
            game.getEstimatedPlaytimeMinutes(),
            game.getGenre() != null ? game.getGenre().name() : null,
            toAchievementDtos(game.getAchievements()),
            toConfigurationDto(game.getConfiguration()),
            game.isActive(),
            game.getCreatedAt(),
            game.getUpdatedAt()
        );
    }

    private List<AchievementDto> toAchievementDtos(List<Achievement> achievements) {
        return achievements.stream()
            .map(this::toAchievementDto)
            .toList();
    }

    private AchievementDto toAchievementDto(Achievement achievement) {
        return new AchievementDto(
            achievement.getId().id().toString(),
            achievement.getAchievementName(),
            achievement.getAchievementDescription(),
            achievement.getImageUrl(),
            achievement.getPoints()
        );
    }

    private GameConfigurationDto toConfigurationDto(GameConfiguration configuration) {
        return new GameConfigurationDto(
            configuration.getFrontendUrl(),
            configuration.getMinPlayers(),
            configuration.getMaxPlayers(),
            configuration.getEstimatedPlayTime()
        );
    }
}