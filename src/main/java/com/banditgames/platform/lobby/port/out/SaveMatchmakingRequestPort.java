package com.banditgames.platform.lobby.port.out;

import com.banditgames.platform.lobby.domain.MatchmakingRequest;

public interface SaveMatchmakingRequestPort {
    MatchmakingRequest saveMatchmakingRequest(MatchmakingRequest request);
}