package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.players.domain.PlayerId;

public record InviteToLobbyCommand(
    LobbyId lobbyId,
    PlayerId inviterId,
    PlayerId inviteeId
) {}
