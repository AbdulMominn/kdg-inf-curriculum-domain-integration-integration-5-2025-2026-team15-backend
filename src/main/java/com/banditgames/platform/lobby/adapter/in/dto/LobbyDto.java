package com.banditgames.platform.lobby.adapter.in.dto;

import java.time.Instant;
import java.util.List;

public record LobbyDto(
    String id,
    String gameId,
    String hostPlayerId,
    int maxPlayers,
    int currentPlayerCount,
    String status,
    boolean isPublic,
    boolean requiresPassword,
    boolean allowSpectators,
    boolean useAiOpponent,
    String aiDifficulty,
    String externalGameId,
    String externalGameUrl,
    List<LobbyParticipantDto> participants,
    Instant createdAt,
    Instant startedAt,
    Instant endedAt,
    String winningPlayerId,
    boolean canStart
) {}