package com.banditgames.platform.players.port.out;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.PlayerId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadFriendshipPort {
    List<Friendship> loadAcceptedFriendships(PlayerId playerId);
    List<Friendship> loadPendingFriendships(PlayerId playerId);
    Optional<Friendship> loadFriendship(UUID friendshipId);
}
