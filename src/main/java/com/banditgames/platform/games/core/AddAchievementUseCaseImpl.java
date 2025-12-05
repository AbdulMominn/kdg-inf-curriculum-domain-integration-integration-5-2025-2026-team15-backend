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

import java.util.List;

@Service
public class AddAchievementUseCaseImpl implements AddAchievementUseCase {
    
    private final LoadGamePort loadGamePort;
    private final List<SaveGamePort> saveGamePorts;
    
    public AddAchievementUseCaseImpl(LoadGamePort loadGamePort, List<SaveGamePort> saveGamePorts) {
        this.loadGamePort = loadGamePort;
        this.saveGamePorts = saveGamePorts;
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
        
        // Execute all ports (JPA persistence, event publishing, etc.)
        saveGamePorts.forEach(port -> port.saveGame(game));
        
        // Commit events AFTER all ports have processed
        game.commitEvents();
        
        return achievement.getId();
    }
}