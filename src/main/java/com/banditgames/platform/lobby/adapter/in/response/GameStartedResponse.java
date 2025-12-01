package com.banditgames.platform.lobby.adapter.in.response;

public record GameStartedResponse(
    String lobbyId,
    String externalGameId,
    String gameUrl
) {}