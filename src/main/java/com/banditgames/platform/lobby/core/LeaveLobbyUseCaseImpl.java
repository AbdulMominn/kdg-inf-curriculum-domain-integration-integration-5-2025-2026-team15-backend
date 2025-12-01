package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.LobbyStatus;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.LeaveLobbyUseCase;
import com.banditgames.platform.lobby.port.out.DeleteLobbyPort;
import com.banditgames.platform.lobby.port.out.LobbyEventPublisherPort;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LeaveLobbyUseCaseImpl implements LeaveLobbyUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final SaveLobbyPort saveLobbyPort;
    private final DeleteLobbyPort deleteLobbyPort;
    private final LobbyEventPublisherPort eventPublisherPort;

    public LeaveLobbyUseCaseImpl(LoadLobbyPort loadLobbyPort,
                                  SaveLobbyPort saveLobbyPort,
                                  DeleteLobbyPort deleteLobbyPort,
                                  LobbyEventPublisherPort eventPublisherPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPort = saveLobbyPort;
        this.deleteLobbyPort = deleteLobbyPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    @Transactional
    public void leaveLobby(UUID lobbyId, UUID playerId) {
        Lobby lobby = loadLobbyPort.loadLobby(LobbyId.of(lobbyId))
            .orElseThrow(() -> new LobbyNotFoundException(lobbyId));

        lobby.removeParticipant(playerId);

        if (lobby.getStatus() == LobbyStatus.CANCELED) {
            saveLobbyPort.saveLobby(lobby);
            eventPublisherPort.publishLobbyCanceled(lobby);
        } else {
            saveLobbyPort.saveLobby(lobby);
            eventPublisherPort.publishPlayerLeft(lobby, playerId);
        }
    }
}