package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.port.in.UpdateGameCommand;
import com.banditgames.platform.games.port.in.UpdateGameUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateGameUseCaseImpl implements UpdateGameUseCase {
    
    private final LoadGamePort loadGamePort;
    private final SaveGamePort saveGamePort;
    
    public UpdateGameUseCaseImpl(LoadGamePort loadGamePort, SaveGamePort saveGamePort) {
        this.loadGamePort = loadGamePort;
        this.saveGamePort = saveGamePort;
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
        
        saveGamePort.saveGame(game);
    }
}