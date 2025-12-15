package com.banditgames.platform.players.port.in;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.PlayerId;
import java.util.List;

public interface GetPlayerFriendRequestsUseCase {
    List<Friendship> getPlayerFriendRequests(PlayerId playerId);
}
