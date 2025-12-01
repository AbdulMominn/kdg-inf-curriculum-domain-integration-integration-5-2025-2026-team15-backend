package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.*;
import com.banditgames.platform.lobby.port.out.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MatchmakingService {

    private static final Logger log = LoggerFactory.getLogger(MatchmakingService.class);

    private final LoadMatchmakingRequestPort loadMatchmakingRequestPort;
    private final SaveMatchmakingRequestPort saveMatchmakingRequestPort;
    private final DeleteMatchmakingRequestPort deleteMatchmakingRequestPort;
    private final SaveLobbyPort saveLobbyPort;
    private final GameConfigurationPort gameConfigurationPort;
    private final LobbyEventPublisherPort eventPublisherPort;

    public MatchmakingService(LoadMatchmakingRequestPort loadMatchmakingRequestPort,
                               SaveMatchmakingRequestPort saveMatchmakingRequestPort,
                               DeleteMatchmakingRequestPort deleteMatchmakingRequestPort,
                               SaveLobbyPort saveLobbyPort,
                               GameConfigurationPort gameConfigurationPort,
                               LobbyEventPublisherPort eventPublisherPort) {
        this.loadMatchmakingRequestPort = loadMatchmakingRequestPort;
        this.saveMatchmakingRequestPort = saveMatchmakingRequestPort;
        this.deleteMatchmakingRequestPort = deleteMatchmakingRequestPort;
        this.saveLobbyPort = saveLobbyPort;
        this.gameConfigurationPort = gameConfigurationPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Scheduled(fixedRate = 5000) // Run every 5 seconds
    @Transactional
    public void processMatchmakingQueue() {
        List<MatchmakingRequest> pendingRequests = 
            loadMatchmakingRequestPort.loadRequestsByStatus(MatchmakingStatus.PENDING);

        for (int i = 0; i < pendingRequests.size(); i++) {
            MatchmakingRequest request1 = pendingRequests.get(i);
            
            if (!request1.isPending()) {
                continue;
            }

            for (int j = i + 1; j < pendingRequests.size(); j++) {
                MatchmakingRequest request2 = pendingRequests.get(j);
                
                if (!request2.isPending()) {
                    continue;
                }

                if (request1.isCompatibleWith(request2)) {
                    createMatchedLobby(request1, request2);
                    break;
                }
            }
        }

        expireOldRequests();
    }

    private void createMatchedLobby(MatchmakingRequest request1, MatchmakingRequest request2) {
        log.info("Match found between players {} and {}", 
                 request1.getPlayerId(), request2.getPlayerId());

        GameConfigurationPort.GameConfig gameConfig = gameConfigurationPort
            .getGameConfiguration(request1.getGameId())
            .orElseThrow(() -> new IllegalStateException("Game not found"));

        Lobby lobby = Lobby.createPublic(
            request1.getGameId(),
            request1.getPlayerId(),
            gameConfig.maxPlayers()
        );

        // Add second player
        lobby.addParticipant(request2.getPlayerId(), null);

        Lobby savedLobby = saveLobbyPort.saveLobby(lobby);

        // Update matchmaking requests
        request1.markMatched(savedLobby.getId().id());
        request2.markMatched(savedLobby.getId().id());

        saveMatchmakingRequestPort.saveMatchmakingRequest(request1);
        saveMatchmakingRequestPort.saveMatchmakingRequest(request2);

        eventPublisherPort.publishMatchFound(request1, request2, savedLobby);
        log.info("Created lobby {} for matched players", savedLobby.getId().id());
    }

    private void expireOldRequests() {
        List<MatchmakingRequest> expiredRequests = 
            loadMatchmakingRequestPort.loadExpiredPendingRequests();

        for (MatchmakingRequest request : expiredRequests) {
            request.expire();
            saveMatchmakingRequestPort.saveMatchmakingRequest(request);
            log.debug("Expired matchmaking request: {}", request.getId());
        }
    }
}