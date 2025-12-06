package com.banditgames.platform.players.port.in;

import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.List;

public interface GetPlayerFriendsUseCase {
    List<Player> getPlayerFriends(PlayerId playerId);
}
