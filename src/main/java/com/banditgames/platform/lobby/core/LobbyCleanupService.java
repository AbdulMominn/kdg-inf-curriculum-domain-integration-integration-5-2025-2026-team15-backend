package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyStatus;
import com.banditgames.platform.lobby.port.out.DeleteLobbyPort;
import com.banditgames.platform.lobby.port.out.DeleteMatchmakingRequestPort;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class LobbyCleanupService {

    private static final Logger log = LoggerFactory.getLogger(LobbyCleanupService.class);
    private static final Duration LOBBY_TIMEOUT = Duration.ofMinutes(30);

    private final LoadLobbyPort loadLobbyPort;
    private final SaveLobbyPort saveLobbyPort;
    private final DeleteLobbyPort deleteLobbyPort;
    private final DeleteMatchmakingRequestPort deleteMatchmakingRequestPort;

    public LobbyCleanupService(LoadLobbyPort loadLobbyPort,
                                SaveLobbyPort saveLobbyPort,
                                DeleteLobbyPort deleteLobbyPort,
                                DeleteMatchmakingRequestPort deleteMatchmakingRequestPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPort = saveLobbyPort;
        this.deleteLobbyPort = deleteLobbyPort;
        this.deleteMatchmakingRequestPort = deleteMatchmakingRequestPort;
    }

    @Scheduled(fixedRate = 60000) // Run every minute
    @Transactional
    public void cleanupStaleLobbies() {
        List<Lobby> waitingLobbies = loadLobbyPort.loadLobbiesByStatus(LobbyStatus.WAITING_FOR_PLAYERS);
        Instant cutoffTime = Instant.now().minus(LOBBY_TIMEOUT);

        int canceledCount = 0;
        for (Lobby lobby : waitingLobbies) {
            if (lobby.getCreatedAt().isBefore(cutoffTime)) {
                lobby.cancel();
                saveLobbyPort.saveLobby(lobby);
                canceledCount++;
                log.debug("Canceled stale lobby: {}", lobby.getId().id());
            }
        }

        if (canceledCount > 0) {
            log.info("Canceled {} stale lobbies", canceledCount);
        }

        // Clean up expired matchmaking requests
        int deletedRequests = deleteMatchmakingRequestPort.deleteExpiredRequests();
        if (deletedRequests > 0) {
            log.info("Deleted {} expired matchmaking requests", deletedRequests);
        }
    }
}