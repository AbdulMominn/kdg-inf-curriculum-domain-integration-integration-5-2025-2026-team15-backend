package com.banditgames.platform.lobby.port.in;

import java.util.UUID;

public interface CancelMatchmakingUseCase {
    void cancelMatchmaking(UUID playerId);
}