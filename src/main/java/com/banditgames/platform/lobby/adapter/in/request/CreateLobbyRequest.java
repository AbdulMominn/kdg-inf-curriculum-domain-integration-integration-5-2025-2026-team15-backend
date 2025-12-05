package com.banditgames.platform.lobby.adapter.in.request;

public record CreateLobbyRequest(
    String gameId,
    boolean isPublic,
    String password,
    int maxPlayers,
    boolean aiOpponentEnabled,
    String aiDifficulty
) {}
