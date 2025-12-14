package com.banditgames.platform.players.port.in;

import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.domain.PlayerSettings;

public record CreatePlayerCommand(
    PlayerId id,
    String username,
    String email,
    String displayName,
    String avatarUrl,
    String bio,
    PlayerSettings settings
) {
}