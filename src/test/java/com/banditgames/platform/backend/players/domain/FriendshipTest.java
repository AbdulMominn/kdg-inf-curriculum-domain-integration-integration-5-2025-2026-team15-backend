package com.banditgames.platform.backend.players.domain;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.FriendshipStatus;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class FriendshipTest {
    @Test
    void requestFriendshipShouldCreatePendingFriendship() {
        UUID requestId = UUID.randomUUID();
        UUID reciepientId = UUID.randomUUID();

        Friendship friendship = Friendship.request(requestId, reciepientId);

        assertEquals(requestId, friendship.getRequesterId());
        assertEquals(reciepientId, friendship.getRecipientId());
        assertEquals(FriendshipStatus.PENDING, friendship.getStatus());
    }

    @Test
    void acceptFriendshipShouldSetStatusAccepted() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();

        Friendship friendship = Friendship.request(requestId, recipientId);
        friendship.accept(recipientId);

        assertEquals(FriendshipStatus.ACCEPTED, friendship.getStatus());
        assertNotNull(friendship.getRespondedAt());
    }

    @Test
    void acceptFriendshipShouldThrowWhenNonRecipentTriesToAccept() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();
        UUID randomOtherPlayer = UUID.randomUUID();

        Friendship friendship = Friendship.request(requestId, recipientId);

        assertThrows(IllegalArgumentException.class, () -> friendship.accept(randomOtherPlayer));
    }

    @Test
    void acceptFriendshipShouldThrowWhenFriendshipIsNotPending() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();
        Friendship friendship = Friendship.request(requestId, recipientId);

        friendship.reject();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> friendship.accept(recipientId)
        );

        assertEquals("Can only accept pending friend requests", exception.getMessage());
    }

    @Test
    void rejectShouldSetStatusRejected() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();
        Friendship friendship = Friendship.request(requestId, recipientId);

        friendship.reject();

        assertEquals(FriendshipStatus.REJECTED, friendship.getStatus());
        assertNotNull(friendship.getRespondedAt());
    }

    @Test
    void rejectShouldThrowWhenStatusIsNotPending() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();
        Friendship friendship = Friendship.request(requestId, recipientId);

        friendship.reject();

        IllegalStateException exception = assertThrows(
                IllegalStateException.class, () -> friendship.reject()
        );
        assertEquals("Can only reject pending friend requests", exception.getMessage());
    }

    @Test
    void blockShouldSetStatusBlocked() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();
        Friendship friendship = Friendship.request(requestId, recipientId);

        friendship.block();

        assertEquals(FriendshipStatus.BLOCKED, friendship.getStatus());
        assertNotNull(friendship.getRespondedAt());
    }

    @Test
    void isPendingShouldReturnTrueWhenStatusIsPending() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();

        Friendship friendship = Friendship.request(requestId, recipientId);

        assertTrue(friendship.isPending());

        friendship.reject();
        assertFalse(friendship.isPending());
    }

    @Test
    void isAcceptedShouldReturnTrueWhenAccepted() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();

        Friendship friendship = Friendship.request(requestId, recipientId);
        assertFalse(friendship.isAccepted());

        friendship.accept(recipientId);
        assertTrue(friendship.isAccepted());
    }

    @Test
    void involvesPlayerShouldReturnAnyPlayerInvolved() {
        UUID requestId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();

        Friendship friendship = Friendship.request(requestId, recipientId);

        assertTrue(friendship.involvesPlayer(requestId));
        assertTrue(friendship.involvesPlayer(recipientId));
        assertFalse(friendship.involvesPlayer(otherId));
    }
}

