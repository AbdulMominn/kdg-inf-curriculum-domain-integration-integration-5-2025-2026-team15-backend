package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.common.domain.SkillLevel;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.players.domain.PlayerId;

public record CreateLobbyCommand(
    PlayerId hostPlayerId,
    String hostDisplayName,
    GameId gameId,
    boolean isPublic,
    String password,
    int maxPlayers,
    boolean aiOpponentEnabled,
    SkillLevel aiDifficulty
) {}
