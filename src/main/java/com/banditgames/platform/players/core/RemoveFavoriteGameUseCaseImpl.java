package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.port.in.RemoveFavoriteGameCommand;
import com.banditgames.platform.players.port.in.RemoveFavoriteGameUseCase;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import com.banditgames.platform.players.port.out.SavePlayerPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RemoveFavoriteGameUseCaseImpl implements RemoveFavoriteGameUseCase {

    private final LoadPlayerPort loadPlayerPort;
    private final List<SavePlayerPort> savePlayerPorts;

    public RemoveFavoriteGameUseCaseImpl(LoadPlayerPort loadPlayerPort,
                                         List<SavePlayerPort> savePlayerPorts) {
        this.loadPlayerPort = loadPlayerPort;
        this.savePlayerPorts = savePlayerPorts;
    }

    @Override
    @Transactional
    public void removeFavoriteGame(RemoveFavoriteGameCommand command) {
        Player player = loadPlayerPort
            .loadPlayer(command.playerId())
            .orElseThrow(() -> new IllegalArgumentException("Player not found"));
        player.updateSettings(player.getSettings().removeFavoriteGame(command.gameId()));
        savePlayerPorts.forEach(port -> port.savePlayer(player));
    }
}
