package com.banditgames.platform.lobby.port.in;

import java.util.UUID;

public record StartGameResult(
    UUID lobbyId,
    String externalGameId,
    String gameUrl
) {}