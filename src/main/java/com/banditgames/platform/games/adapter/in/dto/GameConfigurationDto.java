package com.banditgames.platform.games.adapter.in.dto;

public record GameConfigurationDto(
    String gameUrl,
    int minPlayers,
    int maxPlayers,
    int estimatedPlayTime
) {}