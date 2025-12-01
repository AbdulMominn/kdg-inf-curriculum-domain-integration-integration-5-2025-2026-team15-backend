package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.LobbySettings;
import com.banditgames.platform.lobby.domain.exceptions.PlayerAlreadyInLobbyException;
import com.banditgames.platform.lobby.port.in.CreateLobbyCommand;
import com.banditgames.platform.lobby.port.in.CreateLobbyUseCase;
import com.banditgames.platform.lobby.port.out.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateLobbyUseCaseImpl implements CreateLobbyUseCase {

    private final SaveLobbyPort saveLobbyPort;
    private final LoadLobbyPort loadLobbyPort;
    private final GameConfigurationPort gameConfigurationPort;
    private final PlayerLobbyValidationPort playerValidationPort;
    private final LobbyEventPublisherPort eventPublisherPort;

    public CreateLobbyUseCaseImpl(SaveLobbyPort saveLobbyPort,
                                   LoadLobbyPort loadLobbyPort,
                                   GameConfigurationPort gameConfigurationPort,
                                   PlayerLobbyValidationPort playerValidationPort,
                                   LobbyEventPublisherPort eventPublisherPort) {
        this.saveLobbyPort = saveLobbyPort;
        this.loadLobbyPort = loadLobbyPort;
        this.gameConfigurationPort = gameConfigurationPort;
        this.playerValidationPort = playerValidationPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    @Transactional
    public LobbyId createLobby(CreateLobbyCommand command) {
        validatePlayerCanCreateLobby(command.hostPlayerId());
        validateGameConfiguration(command);

        LobbySettings settings = LobbySettings.custom(
            command.isPublic(),
            command.password(),
            command.allowSpectators(),
            command.useAiOpponent(),
            command.aiDifficulty()
        );

        Lobby lobby = Lobby.create(
            command.gameId(),
            command.hostPlayerId(),
            command.maxPlayers(),
            settings
        );

        Lobby savedLobby = saveLobbyPort.saveLobby(lobby);
        eventPublisherPort.publishLobbyCreated(savedLobby);

        return savedLobby.getId();
    }

    private void validatePlayerCanCreateLobby(java.util.UUID playerId) {
        if (!playerValidationPort.playerExists(playerId)) {
            throw new IllegalArgumentException("Player does not exist: " + playerId);
        }

        if (loadLobbyPort.isPlayerInAnyActiveLobby(playerId)) {
            throw new PlayerAlreadyInLobbyException(playerId);
        }
    }

    private void validateGameConfiguration(CreateLobbyCommand command) {
        GameConfigurationPort.GameConfig config = gameConfigurationPort
            .getGameConfiguration(command.gameId())
            .orElseThrow(() -> new IllegalArgumentException("Game not found: " + command.gameId()));

        if (!gameConfigurationPort.isGameActive(command.gameId())) {
            throw new IllegalArgumentException("Game is not active: " + command.gameId());
        }

        if (command.maxPlayers() < config.minPlayers() || command.maxPlayers() > config.maxPlayers()) {
            throw new IllegalArgumentException(
                String.format("Max players must be between %d and %d", config.minPlayers(), config.maxPlayers())
            );
        }

        if (command.useAiOpponent() && !config.supportsAi()) {
            throw new IllegalArgumentException("Game does not support AI opponents");
        }
    }
}