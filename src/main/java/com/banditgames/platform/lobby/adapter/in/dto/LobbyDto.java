package com.banditgames.platform.lobby.adapter.in.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record LobbyDto(
    String id,
    String gameId,
    String gameName,
    String hostPlayerId,
    String status,
    boolean isPublic,
    int maxPlayers,
    int currentPlayerCount,
    boolean aiOpponentEnabled,
    String aiDifficulty,
    List<LobbyParticipantDto> participants,
    Instant createdAt,
    Instant expiresAt,
    String gameSessionId,
    Map<String, String> playerGameUrls,
    String winnerPlayerId
) {}
