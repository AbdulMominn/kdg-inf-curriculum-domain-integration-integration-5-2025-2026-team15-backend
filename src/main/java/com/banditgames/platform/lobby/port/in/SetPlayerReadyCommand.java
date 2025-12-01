package com.banditgames.platform.lobby.port.in;

import java.util.UUID;

public record SetPlayerReadyCommand(
    UUID lobbyId,
    UUID playerId,
    boolean ready
) {}