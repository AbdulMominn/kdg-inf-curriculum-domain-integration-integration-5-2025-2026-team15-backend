package com.banditgames.platform.lobby.adapter.out.dto;

import java.util.Map;

public record GameSessionDetailsResponse(
    String sessionId,
    String status,
    Map<String, String> players,
    String gameUrl
) {
}
