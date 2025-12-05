package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.port.in.ActivateGameUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivateGameUseCaseImpl implements ActivateGameUseCase {
    
    private final LoadGamePort loadGamePort;
    private final List<SaveGamePort> saveGamePorts;
    
    public ActivateGameUseCaseImpl(LoadGamePort loadGamePort, List<SaveGamePort> saveGamePorts) {
        this.loadGamePort = loadGamePort;
        this.saveGamePorts = saveGamePorts;
    }
    
    @Override
    @Transactional
    public void activateGame(GameId gameId) {
        Game game = loadGamePort.loadGame(gameId)
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        game.activate();
        
        // Execute all ports (JPA persistence, event publishing, etc.)
        saveGamePorts.forEach(port -> port.saveGame(game));
        
        // Commit events AFTER all ports have processed
        game.commitEvents();
    }
    
    @Override
    @Transactional
    public void deactivateGame(GameId gameId) {
        Game game = loadGamePort.loadGame(gameId)
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        game.deactivate();
        
        // Execute all ports (JPA persistence, event publishing, etc.)
        saveGamePorts.forEach(port -> port.saveGame(game));
        
        // Commit events AFTER all ports have processed
        game.commitEvents();
    }
}