package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.lobby.domain.MatchmakingRequest;

import java.util.Optional;
import java.util.UUID;

public interface GetMatchmakingStatusUseCase {
    Optional<MatchmakingRequest> getMatchmakingStatus(UUID playerId);
}