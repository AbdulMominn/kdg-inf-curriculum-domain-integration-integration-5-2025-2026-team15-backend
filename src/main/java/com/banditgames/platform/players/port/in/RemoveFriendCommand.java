package com.banditgames.platform.players.port.in;

import com.banditgames.platform.players.domain.PlayerId;

public record RemoveFriendCommand(
    PlayerId playerId,
    PlayerId friendId
) {}
