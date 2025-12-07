package com.banditgames.platform.players.port.in;

import com.banditgames.platform.players.domain.PlayerId;

import java.util.UUID;

public record AcceptFriendRequestCommand(
    UUID friendshipId,
    PlayerId playerId
) {
}
