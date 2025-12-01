package com.banditgames.platform.lobby.adapter.in.dto;

public record LobbySettingsDto(
    boolean isPublic,
    boolean requiresPassword,
    boolean allowSpectators,
    boolean useAiOpponent,
    String aiDifficulty
) {}