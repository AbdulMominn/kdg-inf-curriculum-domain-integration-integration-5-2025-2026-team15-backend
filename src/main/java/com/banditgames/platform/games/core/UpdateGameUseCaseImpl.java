package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.port.in.UpdateGameCommand;
import com.banditgames.platform.games.port.in.UpdateGameUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UpdateGameUseCaseImpl implements UpdateGameUseCase {
    
    private final LoadGamePort loadGamePort;
    private final List<SaveGamePort> saveGamePorts;
    
    public UpdateGameUseCaseImpl(LoadGamePort loadGamePort, List<SaveGamePort> saveGamePorts) {
        this.loadGamePort = loadGamePort;
        this.saveGamePorts = saveGamePorts;
    }
    
    @Override
    @Transactional
    public void updateGame(UpdateGameCommand command) {
        Game game = loadGamePort.loadGame(command.gameId())
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        game.updateDetails(
            command.name(),
            command.author(),
            command.rules(),
            command.description(),
            command.thumbnailUrl(),
            command.genre(),
            command.estimatedPlaytimeMinutes()
        );
        
        // Execute all ports (JPA persistence, event publishing, etc.)
        // Ports have NO side effects on domain objects
        saveGamePorts.forEach(port -> port.saveGame(game));
        
        // Commit events AFTER all ports have processed
        game.commitEvents();
    }
}