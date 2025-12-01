package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.exceptions.InvalidLobbyStateException;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.domain.exceptions.NotLobbyHostException;
import com.banditgames.platform.lobby.port.in.InviteToLobbyCommand;
import com.banditgames.platform.lobby.port.in.InviteToLobbyUseCase;
import com.banditgames.platform.lobby.port.out.LobbyEventPublisherPort;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.PlayerLobbyValidationPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InviteToLobbyUseCaseImpl implements InviteToLobbyUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final PlayerLobbyValidationPort playerValidationPort;
    private final LobbyEventPublisherPort eventPublisherPort;

    public InviteToLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort,
                                     PlayerLobbyValidationPort playerValidationPort,
                                     LobbyEventPublisherPort eventPublisherPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.playerValidationPort = playerValidationPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    @Transactional
    public void inviteToLobby(InviteToLobbyCommand command) {
        Lobby lobby = loadLobbyPort.loadLobby(LobbyId.of(command.lobbyId()))
            .orElseThrow(() -> new LobbyNotFoundException(command.lobbyId()));

        validateInvitation(lobby, command);

        eventPublisherPort.publishLobbyInvitation(
            command.lobbyId(),
            command.invitedPlayerId(),
            command.invitingPlayerId()
        );
    }

    private void validateInvitation(Lobby lobby, InviteToLobbyCommand command) {
        if (!lobby.hasPlayer(command.invitingPlayerId())) {
            throw new InvalidLobbyStateException(lobby.getId().id(), 
                "Inviting player is not in the lobby");
        }

        if (!playerValidationPort.playerExists(command.invitedPlayerId())) {
            throw new IllegalArgumentException("Invited player does not exist: " + command.invitedPlayerId());
        }

        if (lobby.isFull()) {
            throw new InvalidLobbyStateException(lobby.getId().id(), "Lobby is full");
        }

        if (loadLobbyPort.isPlayerInAnyActiveLobby(command.invitedPlayerId())) {
            throw new InvalidLobbyStateException(lobby.getId().id(), 
                "Invited player is already in another lobby");
        }
    }
}