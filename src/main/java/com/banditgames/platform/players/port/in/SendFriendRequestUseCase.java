package com.banditgames.platform.players.port.in;

import java.util.UUID;

public interface SendFriendRequestUseCase {
    UUID sendFriendRequest(SendFriendRequestCommand command);
}
