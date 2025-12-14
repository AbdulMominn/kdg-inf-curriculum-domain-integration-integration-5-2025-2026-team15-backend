package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.port.in.RemoveFriendCommand;
import com.banditgames.platform.players.port.in.RemoveFriendUseCase;
import com.banditgames.platform.players.port.out.DeleteFriendshipPort;
import com.banditgames.platform.players.port.out.LoadFriendshipPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RemoveFriendUseCaseImpl implements RemoveFriendUseCase {

    private final LoadFriendshipPort loadFriendshipPort;
    private final List<DeleteFriendshipPort> deleteFriendshipPorts;

    public RemoveFriendUseCaseImpl(LoadFriendshipPort loadFriendshipPort,
                                   List<DeleteFriendshipPort> deleteFriendshipPorts) {
        this.loadFriendshipPort = loadFriendshipPort;
        this.deleteFriendshipPorts = deleteFriendshipPorts;
    }

    @Override
    @Transactional
    public void removeFriend(RemoveFriendCommand command) {
        List<Friendship> friendships = loadFriendshipPort.loadAcceptedFriendships(command.playerId());
        Friendship friendship = friendships.stream()
            .filter(f -> f.involvesPlayer(command.friendId().id()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));
        deleteFriendshipPorts.forEach(port -> port.deleteFriendship(friendship.getId()));
    }
}
