package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Achievement;
import com.banditgames.platform.games.domain.AchievementId;
import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.port.in.CompleteGameRegistrationCommand;
import com.banditgames.platform.games.port.in.CompleteGameRegistrationUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CompleteGameRegistrationUseCaseImpl implements CompleteGameRegistrationUseCase {
    
    private final LoadGamePort loadGamePort;
    private final List<SaveGamePort> saveGamePorts;
    
    public CompleteGameRegistrationUseCaseImpl(LoadGamePort loadGamePort, List<SaveGamePort> saveGamePorts) {
        this.loadGamePort = loadGamePort;
        this.saveGamePorts = saveGamePorts;
    }
    
    @Override
    public void completeRegistration(CompleteGameRegistrationCommand command) {
        Game game = loadGamePort.loadGame(command.gameId())
            .orElseThrow(() -> new IllegalArgumentException("Game not found with ID: " + command.gameId()));
        
        List<Achievement> achievements = command.achievements().stream()
            .map(data -> new Achievement(
                new AchievementId(),
                data.code(),
                data.description(),
                "", // iconUrl not provided in message
                0  // points not provided in message
            ))
            .toList();
        
        game.completeRegistration(command.frontendUrl(), command.pictureUrl(), achievements);
        
        saveGamePorts.forEach(port -> port.saveGame(game));
        game.commitEvents();
    }
}
