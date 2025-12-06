package com.banditgames.platform.lobby.port.out;

import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.lobby.domain.GameMetadata;

import java.util.Optional;

public interface LoadGameMetadataPort {
    Optional<GameMetadata> loadGameMetadata(GameId gameId);
}
