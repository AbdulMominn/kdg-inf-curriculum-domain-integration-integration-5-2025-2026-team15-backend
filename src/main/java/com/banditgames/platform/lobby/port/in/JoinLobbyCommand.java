package com.banditgames.platform.lobby.port.in;

import java.util.UUID;

public record JoinLobbyCommand(
    UUID lobbyId,
    UUID playerId,
    String displayName,
    String password
) {
    public static JoinLobbyCommand withoutPassword(UUID lobbyId, UUID playerId, String displayName) {
        return new JoinLobbyCommand(lobbyId, playerId, displayName, null);
    }
}