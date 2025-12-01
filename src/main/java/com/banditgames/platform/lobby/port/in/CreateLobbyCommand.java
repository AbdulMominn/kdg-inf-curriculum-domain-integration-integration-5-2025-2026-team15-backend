package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.lobby.domain.AiDifficulty;

import java.util.UUID;

public record CreateLobbyCommand(
    UUID hostPlayerId,
    UUID gameId,
    int maxPlayers,
    boolean isPublic,
    String password,
    boolean allowSpectators,
    boolean useAiOpponent,
    AiDifficulty aiDifficulty
) {
    public static CreateLobbyCommand publicLobby(UUID hostPlayerId, UUID gameId, int maxPlayers) {
        return new CreateLobbyCommand(hostPlayerId, gameId, maxPlayers, true, null, false, false, null);
    }

    public static CreateLobbyCommand privateLobby(UUID hostPlayerId, UUID gameId, int maxPlayers, String password) {
        return new CreateLobbyCommand(hostPlayerId, gameId, maxPlayers, false, password, false, false, null);
    }

    public static CreateLobbyCommand withAi(UUID hostPlayerId, UUID gameId, AiDifficulty difficulty) {
        return new CreateLobbyCommand(hostPlayerId, gameId, 2, false, null, false, true, difficulty);
    }
}