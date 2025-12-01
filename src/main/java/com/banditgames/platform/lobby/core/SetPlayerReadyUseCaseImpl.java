package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.SetPlayerReadyCommand;
import com.banditgames.platform.lobby.port.in.SetPlayerReadyUseCase;
import com.banditgames.platform.lobby.port.out.LobbyEventPublisherPort;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SetPlayerReadyUseCaseImpl implements SetPlayerReadyUseCase {

    private final LoadLobbyPort loadLobbyPort;
    private final SaveLobbyPort saveLobbyPort;
    private final LobbyEventPublisherPort eventPublisherPort;

    public SetPlayerReadyUseCaseImpl(LoadLobbyPort loadLobbyPort,
                                      SaveLobbyPort saveLobbyPort,
                                      LobbyEventPublisherPort eventPublisherPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPort = saveLobbyPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    @Transactional
    public void setPlayerReady(SetPlayerReadyCommand command) {
        Lobby lobby = loadLobbyPort.loadLobby(LobbyId.of(command.lobbyId()))
            .orElseThrow(() -> new LobbyNotFoundException(command.lobbyId()));

        lobby.setParticipantReady(command.playerId(), command.ready());

        saveLobbyPort.saveLobby(lobby);
        eventPublisherPort.publishPlayerReadyChanged(lobby, command.playerId(), command.ready());
    }
}