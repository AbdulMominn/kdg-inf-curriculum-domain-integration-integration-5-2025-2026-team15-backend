package com.banditgames.platform.lobby.port.in;

import java.util.UUID;

public record InviteToLobbyCommand(
    UUID lobbyId,
    UUID invitingPlayerId,
    UUID invitedPlayerId
) {}