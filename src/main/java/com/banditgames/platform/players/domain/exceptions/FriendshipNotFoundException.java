package com.banditgames.platform.players.domain.exceptions;

import java.util.UUID;

public class FriendshipNotFoundException extends RuntimeException {
    public FriendshipNotFoundException(UUID friendshipId) {
        super("Friendship not found: " + friendshipId);
    }
}