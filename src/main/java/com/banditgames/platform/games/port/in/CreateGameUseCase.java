package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.GameId;

public interface CreateGameUseCase {
    GameId createGame(CreateGameCommand command);
}