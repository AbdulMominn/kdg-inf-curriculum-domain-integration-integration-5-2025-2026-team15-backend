package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.players.domain.SkillLevel;

import java.util.UUID;

public record StartMatchmakingCommand(
    UUID playerId,
    UUID gameId,
    SkillLevel preferredSkillLevel
) {}