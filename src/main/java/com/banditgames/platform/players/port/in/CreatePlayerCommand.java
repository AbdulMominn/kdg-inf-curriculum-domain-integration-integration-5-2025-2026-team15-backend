package com.banditgames.platform.players.port.in;

import com.banditgames.platform.players.domain.PlayerId;

public record CreatePlayerCommand(
    PlayerId id,
    String username,
    String email
) {
}