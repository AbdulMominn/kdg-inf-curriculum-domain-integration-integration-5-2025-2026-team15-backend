package com.banditgames.platform.lobby.adapter.in.dto;

import java.time.Instant;

public record LobbyParticipantDto(
    String playerId,
    String displayName,
    boolean isReady,
    String teamAssignment,
    Instant joinedAt
) {}
