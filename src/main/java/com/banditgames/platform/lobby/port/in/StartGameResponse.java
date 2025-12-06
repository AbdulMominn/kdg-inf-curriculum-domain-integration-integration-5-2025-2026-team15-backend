package com.banditgames.platform.lobby.port.in;

public record StartGameResponse(
    String gameSessionId,
    String gameUrl
) {
}
