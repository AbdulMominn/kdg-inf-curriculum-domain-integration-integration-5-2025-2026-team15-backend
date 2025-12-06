package com.banditgames.platform.players.port.out;

import com.banditgames.platform.players.domain.Friendship;

public interface SaveFriendshipPort {
    Friendship saveFriendship(Friendship friendship);
}
