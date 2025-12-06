package com.banditgames.platform.lobby.adapter.out.dto;

import java.util.Map;

public record CreateGameSessionRequest(
    String sessionId,
    Map<String, String> players
) {
}
