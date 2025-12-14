package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.port.in.AddFavoriteGameCommand;
import com.banditgames.platform.players.port.in.AddFavoriteGameUseCase;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import com.banditgames.platform.players.port.out.SavePlayerPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddFavoriteGameUseCaseImpl implements AddFavoriteGameUseCase {

    private final LoadPlayerPort loadPlayerPort;
    private final List<SavePlayerPort> savePlayerPorts;

    public AddFavoriteGameUseCaseImpl(LoadPlayerPort loadPlayerPort,
                                      List<SavePlayerPort> savePlayerPorts) {
        this.loadPlayerPort = loadPlayerPort;
        this.savePlayerPorts = savePlayerPorts;
    }

    @Override
    @Transactional
    public void addFavoriteGame(AddFavoriteGameCommand command) {
        Player player = loadPlayerPort
            .loadPlayer(command.playerId())
            .orElseThrow(() -> new IllegalArgumentException("Player not found"));
        player.updateSettings(player.getSettings().addFavoriteGame(command.gameId()));
        savePlayerPorts.forEach(port -> port.savePlayer(player));
    }
}
