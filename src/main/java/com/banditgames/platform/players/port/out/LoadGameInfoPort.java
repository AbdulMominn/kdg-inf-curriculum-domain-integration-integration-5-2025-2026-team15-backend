package com.banditgames.platform.players.port.out;

import java.util.Optional;
import java.util.UUID;

public interface LoadGameInfoPort {
    Optional<GameInfo> loadGameInfo(UUID gameId);
    
    record GameInfo(UUID id, String name) {}
}