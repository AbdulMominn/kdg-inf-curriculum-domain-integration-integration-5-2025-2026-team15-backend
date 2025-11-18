package com.banditgames.platform.players.adapter.in.dto;

public record PlayerStatsDto(
    int gamesPlayed,
    int wins,
    int losses,
    int draws,
    double winRate
) {}