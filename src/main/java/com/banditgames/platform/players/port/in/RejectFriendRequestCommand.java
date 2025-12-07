package com.banditgames.platform.players.port.in;

import com.banditgames.platform.players.domain.PlayerId;

import java.util.UUID;

public record RejectFriendRequestCommand(
    UUID friendshipId,
    PlayerId playerId
) {
}
