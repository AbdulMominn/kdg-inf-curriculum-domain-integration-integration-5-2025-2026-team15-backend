package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.MatchmakingRequest;
import com.banditgames.platform.lobby.domain.exceptions.PlayerAlreadyInLobbyException;
import com.banditgames.platform.lobby.port.in.StartMatchmakingCommand;
import com.banditgames.platform.lobby.port.in.StartMatchmakingUseCase;
import com.banditgames.platform.lobby.port.out.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class StartMatchmakingUseCaseImpl implements StartMatchmakingUseCase {

    private final SaveMatchmakingRequestPort saveMatchmakingRequestPort;
    private final LoadMatchmakingRequestPort loadMatchmakingRequestPort;
    private final LoadLobbyPort loadLobbyPort;
    private final PlayerLobbyValidationPort playerValidationPort;
    private final GameConfigurationPort gameConfigurationPort;

    public StartMatchmakingUseCaseImpl(SaveMatchmakingRequestPort saveMatchmakingRequestPort,
                                        LoadMatchmakingRequestPort loadMatchmakingRequestPort,
                                        LoadLobbyPort loadLobbyPort,
                                        PlayerLobbyValidationPort playerValidationPort,
                                        GameConfigurationPort gameConfigurationPort) {
        this.saveMatchmakingRequestPort = saveMatchmakingRequestPort;
        this.loadMatchmakingRequestPort = loadMatchmakingRequestPort;
        this.loadLobbyPort = loadLobbyPort;
        this.playerValidationPort = playerValidationPort;
        this.gameConfigurationPort = gameConfigurationPort;
    }

    @Override
    @Transactional
    public UUID startMatchmaking(StartMatchmakingCommand command) {
        validatePlayerCanQueue(command.playerId());
        validateGame(command.gameId());

        loadMatchmakingRequestPort.loadPendingRequestByPlayer(command.playerId())
            .ifPresent(existing -> {
                throw new IllegalStateException("Player already has a pending matchmaking request");
            });

        MatchmakingRequest request = MatchmakingRequest.create(
            command.playerId(),
            command.gameId(),
            command.preferredSkillLevel()
        );

        MatchmakingRequest saved = saveMatchmakingRequestPort.saveMatchmakingRequest(request);
        return saved.getId();
    }

    private void validatePlayerCanQueue(UUID playerId) {
        if (!playerValidationPort.playerExists(playerId)) {
            throw new IllegalArgumentException("Player does not exist: " + playerId);
        }

        if (loadLobbyPort.isPlayerInAnyActiveLobby(playerId)) {
            throw new PlayerAlreadyInLobbyException(playerId);
        }
    }

    private void validateGame(UUID gameId) {
        if (!gameConfigurationPort.isGameActive(gameId)) {
            throw new IllegalArgumentException("Game is not active: " + gameId);
        }
    }
}