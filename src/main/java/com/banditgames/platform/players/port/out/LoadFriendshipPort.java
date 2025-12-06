package com.banditgames.platform.players.port.out;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.List;

public interface LoadFriendshipPort {
    List<Friendship> loadAcceptedFriendships(PlayerId playerId);
}
