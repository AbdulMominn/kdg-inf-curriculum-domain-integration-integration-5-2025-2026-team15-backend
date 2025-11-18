package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.GameId;

public interface ActivateGameUseCase {
    void activateGame(GameId gameId);
    void deactivateGame(GameId gameId);
}