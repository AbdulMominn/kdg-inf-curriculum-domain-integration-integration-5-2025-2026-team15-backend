package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.port.in.ActivateGameUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActivateGameUseCaseImpl implements ActivateGameUseCase {
    
    private final LoadGamePort loadGamePort;
    private final SaveGamePort saveGamePort;
    
    public ActivateGameUseCaseImpl(LoadGamePort loadGamePort, SaveGamePort saveGamePort) {
        this.loadGamePort = loadGamePort;
        this.saveGamePort = saveGamePort;
    }
    
    @Override
    @Transactional
    public void activateGame(GameId gameId) {
        Game game = loadGamePort.loadGame(gameId)
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        game.activate();
        saveGamePort.saveGame(game);
    }
    
    @Override
    @Transactional
    public void deactivateGame(GameId gameId) {
        Game game = loadGamePort.loadGame(gameId)
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));
        
        game.deactivate();
        saveGamePort.saveGame(game);
    }
}