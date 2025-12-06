package com.banditgames.platform.lobby.adapter.out.dto;

public record CreateGameSessionResponse(
    String status,
    String message,
    GameData data
) {
    public record GameData(
        String gameId,
        String currentFen,
        String status,
        String whitePlayerId,
        String whitePlayerName,
        String blackPlayerId,
        String blackPlayerName
    ) {}
}
