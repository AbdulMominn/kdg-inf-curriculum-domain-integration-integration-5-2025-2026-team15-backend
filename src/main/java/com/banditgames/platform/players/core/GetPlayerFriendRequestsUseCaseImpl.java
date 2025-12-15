package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.port.in.GetPlayerFriendRequestsUseCase;
import com.banditgames.platform.players.port.out.LoadFriendshipPort;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GetPlayerFriendRequestsUseCaseImpl
    implements GetPlayerFriendRequestsUseCase {

    private final LoadFriendshipPort loadFriendshipPort;

    public GetPlayerFriendRequestsUseCaseImpl(
        LoadFriendshipPort loadFriendshipPort
    ) {
        this.loadFriendshipPort = loadFriendshipPort;
    }

    @Override
    public List<Friendship> getPlayerFriendRequests(PlayerId playerId) {
        return loadFriendshipPort.loadPendingFriendships(playerId);
    }
}
