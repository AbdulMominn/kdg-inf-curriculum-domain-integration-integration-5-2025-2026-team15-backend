package com.banditgames.platform.lobby.adapter.in.dto;

import java.time.Instant;

public record LobbyParticipantDto(
    String id,
    String playerId,
    String displayName,
    String teamAssignment,
    boolean isHost,
    boolean ready,
    String result,
    Instant joinedAt
) {}