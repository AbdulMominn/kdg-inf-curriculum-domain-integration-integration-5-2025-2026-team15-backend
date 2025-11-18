package com.banditgames.platform.players.port.in;

import com.banditgames.platform.players.domain.PlayerId;

public interface CreatePlayerUseCase  {
    PlayerId createPlayer(CreatePlayerCommand command);
}