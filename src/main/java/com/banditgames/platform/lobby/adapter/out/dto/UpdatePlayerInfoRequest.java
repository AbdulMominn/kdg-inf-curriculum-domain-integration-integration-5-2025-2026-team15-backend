package com.banditgames.platform.lobby.adapter.out.dto;

import java.util.Map;

public record UpdatePlayerInfoRequest(
    Map<String, String> players
) {
}
