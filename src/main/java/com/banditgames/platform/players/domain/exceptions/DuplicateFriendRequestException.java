package com.banditgames.platform.players.domain.exceptions;

import java.util.UUID;

public class DuplicateFriendRequestException extends RuntimeException {
    public DuplicateFriendRequestException(UUID requesterId, UUID recipientId) {
        super("Friend request already exists between " + requesterId + " and " + recipientId);
    }
}