package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.exceptions.InvalidLobbyPasswordException;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.domain.exceptions.PlayerAlreadyInLobbyException;
import com.banditgames.platform.lobby.port.in.JoinLobbyCommand;
import com.banditgames.platform.lobby.port.in.JoinLobbyUseCase;
import com.banditgames.platform.lobby.port.out.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class JoinLobbyUseCaseImpl implements JoinLobbyUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final SaveLobbyPort saveLobbyPort;
    private final PlayerLobbyValidationPort playerValidationPort;
    private final LobbyEventPublisherPort eventPublisherPort;

    public JoinLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort,
                                 SaveLobbyPort saveLobbyPort,
                                 PlayerLobbyValidationPort playerValidationPort,
                                 LobbyEventPublisherPort eventPublisherPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPort = saveLobbyPort;
        this.playerValidationPort = playerValidationPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    @Transactional
    public void joinLobby(JoinLobbyCommand command) {
        validatePlayerCanJoin(command.playerId());

        Lobby lobby = loadLobbyPort.loadLobby(LobbyId.of(command.lobbyId()))
            .orElseThrow(() -> new LobbyNotFoundException(command.lobbyId()));

        validatePassword(lobby, command.password());

        String displayName = resolveDisplayName(command.playerId(), command.displayName());
        lobby.addParticipant(command.playerId(), displayName);

        saveLobbyPort.saveLobby(lobby);
        eventPublisherPort.publishPlayerJoined(lobby, command.playerId());
    }

    private void validatePlayerCanJoin(UUID playerId) {
        if (!playerValidationPort.playerExists(playerId)) {
            throw new IllegalArgumentException("Player does not exist: " + playerId);
        }

        if (loadLobbyPort.isPlayerInAnyActiveLobby(playerId)) {
            throw new PlayerAlreadyInLobbyException(playerId);
        }
    }

    private void validatePassword(Lobby lobby, String password) {
        if (lobby.getSettings().requiresPassword()) {
            if (password == null || !lobby.getSettings().verifyPassword(password)) {
                throw new InvalidLobbyPasswordException(lobby.getId().id());
            }
        }
    }

    private String resolveDisplayName(UUID playerId, String providedName) {
        if (providedName != null && !providedName.isBlank()) {
            return providedName;
        }
        return playerValidationPort.getPlayerDisplayName(playerId)
            .orElse("Player-" + playerId.toString().substring(0, 8));
    }
}