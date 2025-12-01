package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.MatchmakingRequest;
import com.banditgames.platform.lobby.domain.exceptions.MatchmakingRequestNotFoundException;
import com.banditgames.platform.lobby.port.in.CancelMatchmakingUseCase;
import com.banditgames.platform.lobby.port.out.LoadMatchmakingRequestPort;
import com.banditgames.platform.lobby.port.out.SaveMatchmakingRequestPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CancelMatchmakingUseCaseImpl implements CancelMatchmakingUseCase {

    private final LoadMatchmakingRequestPort loadMatchmakingRequestPort;
    private final SaveMatchmakingRequestPort saveMatchmakingRequestPort;

    public CancelMatchmakingUseCaseImpl(LoadMatchmakingRequestPort loadMatchmakingRequestPort,
                                         SaveMatchmakingRequestPort saveMatchmakingRequestPort) {
        this.loadMatchmakingRequestPort = loadMatchmakingRequestPort;
        this.saveMatchmakingRequestPort = saveMatchmakingRequestPort;
    }

    @Override
    @Transactional
    public void cancelMatchmaking(UUID playerId) {
        MatchmakingRequest request = loadMatchmakingRequestPort.loadPendingRequestByPlayer(playerId)
            .orElseThrow(() -> MatchmakingRequestNotFoundException.forPlayer(playerId));

        request.cancel();
        saveMatchmakingRequestPort.saveMatchmakingRequest(request);
    }
}