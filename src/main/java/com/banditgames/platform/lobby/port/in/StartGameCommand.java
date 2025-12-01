package com.banditgames.platform.lobby.port.in;

import java.util.UUID;

public record StartGameCommand(
    UUID lobbyId,
    UUID requestingPlayerId
) {}