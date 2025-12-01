package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.MatchmakingRequest;
import com.banditgames.platform.lobby.port.in.GetMatchmakingStatusUseCase;
import com.banditgames.platform.lobby.port.out.LoadMatchmakingRequestPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class GetMatchmakingStatusUseCaseImpl implements GetMatchmakingStatusUseCase {

    private final LoadMatchmakingRequestPort loadMatchmakingRequestPort;

    public GetMatchmakingStatusUseCaseImpl(LoadMatchmakingRequestPort loadMatchmakingRequestPort) {
        this.loadMatchmakingRequestPort = loadMatchmakingRequestPort;
    }

    @Override
    public Optional<MatchmakingRequest> getMatchmakingStatus(UUID playerId) {
        return loadMatchmakingRequestPort.loadPendingRequestByPlayer(playerId);
    }
}