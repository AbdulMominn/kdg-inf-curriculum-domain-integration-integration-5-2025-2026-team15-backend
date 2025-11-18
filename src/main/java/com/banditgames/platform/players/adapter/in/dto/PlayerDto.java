package com.banditgames.platform.players.adapter.in.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record PlayerDto(
    String id,
    String username,
    String displayName,
    String email,
    PlayerStatsDto stats,
    PlayerSettingsDto settings,
    Instant createdAt,
    Instant lastSeen
) {}