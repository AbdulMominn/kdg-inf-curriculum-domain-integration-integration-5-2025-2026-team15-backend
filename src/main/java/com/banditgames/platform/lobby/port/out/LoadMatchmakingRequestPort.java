package com.banditgames.platform.lobby.port.out;

import com.banditgames.platform.lobby.domain.MatchmakingRequest;
import com.banditgames.platform.lobby.domain.MatchmakingStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadMatchmakingRequestPort {
    Optional<MatchmakingRequest> loadMatchmakingRequest(UUID requestId);
    
    Optional<MatchmakingRequest> loadPendingRequestByPlayer(UUID playerId);
    
    List<MatchmakingRequest> loadPendingRequestsByGame(UUID gameId);
    
    List<MatchmakingRequest> loadRequestsByStatus(MatchmakingStatus status);
    
    List<MatchmakingRequest> loadExpiredPendingRequests();
}