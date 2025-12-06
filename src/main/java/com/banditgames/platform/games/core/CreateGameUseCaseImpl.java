package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameConfiguration;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.port.in.CreateGameCommand;
import com.banditgames.platform.games.port.in.CreateGameUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CreateGameUseCaseImpl implements CreateGameUseCase {
    
    private final LoadGamePort loadGamePort;
    private final List<SaveGamePort> saveGamePorts;
    
    public CreateGameUseCaseImpl(LoadGamePort loadGamePort, List<SaveGamePort> saveGamePorts) {
        this.loadGamePort = loadGamePort;
        this.saveGamePorts = saveGamePorts;
    }
    
    @Override
    @Transactional
    public GameId createGame(CreateGameCommand command) {
        if (loadGamePort.loadGameByName(command.name()).isPresent()) {
            throw new IllegalStateException("Game with name already exists");
        }
        
        GameConfiguration configuration = new GameConfiguration(
            command.gameUrl(),
            command.minPlayers(),
            command.maxPlayers(),
            command.estimatedPlayTime()
        );
        
        Game game = new Game(
            new GameId(),
            command.name(),
            command.author(),
            command.rules(),
            command.description(),
            command.thumbnailUrl(),
            command.images(),
            command.tags(),
            command.estimatedPlaytimeMinutes(),
            command.genre(),
            configuration
        );
        
        saveGamePorts.forEach(port -> port.saveGame(game));
        
        game.commitEvents();
        
        return game.getId();
    }
}