package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.port.in.RegisterGameNameCommand;
import com.banditgames.platform.games.port.in.RegisterGameNameUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegisterGameNameUseCaseImpl implements RegisterGameNameUseCase {
    
    private final LoadGamePort loadGamePort;
    private final List<SaveGamePort> saveGamePorts;
    
    public RegisterGameNameUseCaseImpl(LoadGamePort loadGamePort, List<SaveGamePort> saveGamePorts) {
        this.loadGamePort = loadGamePort;
        this.saveGamePorts = saveGamePorts;
    }
    
    @Override
    public GameId registerGameName(RegisterGameNameCommand command) {
        if (loadGamePort.loadGameByName(command.name()).isPresent()) {
            throw new IllegalStateException("Game with name '" + command.name() + "' already exists");
        }
        
        int minPlayers = command.minPlayers() != null ? command.minPlayers() : 1;
        int maxPlayers = command.maxPlayers() != null ? command.maxPlayers() : 2;
        int estimatedPlaytime = command.estimatedPlaytimeMinutes() != null ? command.estimatedPlaytimeMinutes() : 0;

        Game game = Game.registerName(
            command.name(),
            command.backendUrl(),
            command.genre(),
            command.author(),
            command.images(),
            command.rules(),
            command.description(),
            estimatedPlaytime,
            minPlayers,
            maxPlayers
        );
        
        saveGamePorts.forEach(port -> port.saveGame(game));
        game.commitEvents();
        
        return game.getId();
    }
}
