package com.banditgames.platform.lobby.port.out;

import java.util.UUID;

public interface DeleteMatchmakingRequestPort {
    void deleteMatchmakingRequest(UUID requestId);
    
    int deleteExpiredRequests();
}