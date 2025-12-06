package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.players.domain.PlayerId;

public interface ToggleReadyUseCase {
    void toggleReady(ToggleReadyCommand command);
}
