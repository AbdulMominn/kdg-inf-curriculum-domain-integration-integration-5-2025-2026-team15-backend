package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.domain.PlayerSettings;
import com.banditgames.platform.players.port.in.CreatePlayerCommand;
import com.banditgames.platform.players.port.in.CreatePlayerUseCase;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import com.banditgames.platform.players.port.out.SavePlayerPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CreatePlayerUseCaseImpl implements CreatePlayerUseCase {
    
    private final LoadPlayerPort loadPlayerPort;
    private final List<SavePlayerPort> savePlayerPorts;
    
    public CreatePlayerUseCaseImpl(LoadPlayerPort loadPlayerPort,
                                   List<SavePlayerPort> savePlayerPorts) {
        this.loadPlayerPort = loadPlayerPort;
        this.savePlayerPorts = savePlayerPorts;
    }
    
    @Override
    @Transactional
    public PlayerId createPlayer(CreatePlayerCommand command) {
        if (loadPlayerPort.loadPlayerByUsername(command.username()).isPresent()) {
            throw new IllegalStateException("Username already exists");
        }
        
        if (loadPlayerPort.loadPlayerByEmail(command.email()).isPresent()) {
            throw new IllegalStateException("Email already exists");
        }
        
        Player player = new Player(
                command.id(),
                command.username(),
                command.displayName(),
                command.avatarUrl(),
                command.bio(),
                command.email(),
                new PlayerSettings(
                        command.settings().isNotificationsEnabled(),
                        command.settings().isFriendRequestsEnabled()
                )

        );
        
        savePlayerPorts.forEach(port -> port.savePlayer(player));
        
        return player.getId();
    }
}