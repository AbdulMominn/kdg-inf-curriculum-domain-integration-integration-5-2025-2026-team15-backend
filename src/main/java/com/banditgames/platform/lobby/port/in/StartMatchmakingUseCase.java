package com.banditgames.platform.lobby.port.in;

import java.util.UUID;

public interface StartMatchmakingUseCase {
    UUID startMatchmaking(StartMatchmakingCommand command);
}