package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.StartGameCommand;
import com.banditgames.platform.lobby.port.in.StartGameResult;
import com.banditgames.platform.lobby.port.in.StartGameUseCase;
import com.banditgames.platform.lobby.port.out.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StartGameUseCaseImpl implements StartGameUseCase {

    private static final Logger log = LoggerFactory.getLogger(StartGameUseCaseImpl.class);

    private final LoadLobbyPort loadLobbyPort;
    private final SaveLobbyPort saveLobbyPort;
    private final ExternalGamePort externalGamePort;
    private final LobbyEventPublisherPort eventPublisherPort;

    @Value("${platform.callback.url:http://localhost:8080}")
    private String platformCallbackUrl;

    public StartGameUseCaseImpl(LoadLobbyPort loadLobbyPort,
                                 SaveLobbyPort saveLobbyPort,
                                 ExternalGamePort externalGamePort,
                                 LobbyEventPublisherPort eventPublisherPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPort = saveLobbyPort;
        this.externalGamePort = externalGamePort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    @Transactional
    public StartGameResult startGame(StartGameCommand command) {
        Lobby lobby = loadLobbyPort.loadLobby(LobbyId.of(command.lobbyId()))
            .orElseThrow(() -> new LobbyNotFoundException(command.lobbyId()));

        String externalGameId = externalGamePort.createExternalGame(lobby.getGameId());
        log.info("Created external game with ID: {}", externalGameId);

        updateExternalGamePlayers(lobby, externalGameId);

        String callbackUrl = platformCallbackUrl + "/api/lobbies/" + lobby.getId().id() + "/callback";
        String gameUrl = externalGamePort.registerAndGetGameUrl(externalGameId, callbackUrl);
        log.info("Game registered with URL: {}", gameUrl);

        lobby.startGame(command.requestingPlayerId(), externalGameId, gameUrl);
        saveLobbyPort.saveLobby(lobby);

        eventPublisherPort.publishGameStarted(lobby);

        return new StartGameResult(
            lobby.getId().id(),
            externalGameId,
            gameUrl
        );
    }

    private void updateExternalGamePlayers(Lobby lobby, String externalGameId) {
        LobbyParticipant whitePlayer = lobby.getParticipantByTeam("WHITE")
            .orElseThrow(() -> new IllegalStateException("No WHITE player found"));
        
        LobbyParticipant blackPlayer = lobby.getParticipantByTeam("BLACK")
            .orElseThrow(() -> new IllegalStateException("No BLACK player found"));

        externalGamePort.updatePlayerInfo(
            externalGameId,
            whitePlayer.getPlayerId(),
            whitePlayer.getDisplayName() != null ? whitePlayer.getDisplayName() : "Player White",
            blackPlayer.getPlayerId(),
            blackPlayer.getDisplayName() != null ? blackPlayer.getDisplayName() : "Player Black"
        );
    }
}