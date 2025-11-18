package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Achievement;
import com.banditgames.platform.games.domain.AchievementId;
import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.port.in.AddAchievementCommand;
import com.banditgames.platform.games.port.in.AddAchievementUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddAchievementUseCaseImpl implements AddAchievementUseCase {
    
    private final LoadGamePort loadGamePort;
    private final SaveGamePort saveGamePort;
    
    public AddAchievementUseCaseImpl(LoadGamePort loadGamePort, SaveGamePort saveGamePort) {
        this.loadGamePort = loadGamePort;
        this.saveGamePort = saveGamePort;
    }
    
    @Override
    @Transactional
    public AchievementId addAchievement(AddAchievementCommand command) {
        Game game = loadGamePort.loadGame(command.gameId())
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        Achievement achievement = new Achievement(
            command.achievementName(),
            command.achievementDescription(),
            command.imageUrl(),
            command.points()
        );
        
        game.addAchievement(achievement);
        saveGamePort.saveGame(game);
        
        return achievement.getId();
    }
}