package com.banditgames.platform.lobby.adapter.in.dto;

import java.time.Instant;

public record MatchmakingStatusDto(
    String requestId,
    String gameId,
    String status,
    String preferredSkillLevel,
    String matchedLobbyId,
    Instant createdAt,
    Instant expiresAt,
    long secondsRemaining
) {}