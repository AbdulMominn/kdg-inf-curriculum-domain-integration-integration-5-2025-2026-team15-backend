package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.port.in.RejectFriendRequestCommand;
import com.banditgames.platform.players.port.in.RejectFriendRequestUseCase;
import com.banditgames.platform.players.port.out.LoadFriendshipPort;
import com.banditgames.platform.players.port.out.SaveFriendshipPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RejectFriendRequestUseCaseImpl implements RejectFriendRequestUseCase {
    
    private final LoadFriendshipPort loadFriendshipPort;
    private final List<SaveFriendshipPort> saveFriendshipPorts;
    
    public RejectFriendRequestUseCaseImpl(LoadFriendshipPort loadFriendshipPort,
                                         List<SaveFriendshipPort> saveFriendshipPorts) {
        this.loadFriendshipPort = loadFriendshipPort;
        this.saveFriendshipPorts = saveFriendshipPorts;
    }
    
    @Override
    @Transactional
    public void rejectFriendRequest(RejectFriendRequestCommand command) {
        Friendship friendship = loadFriendshipPort.loadFriendship(command.friendshipId())
            .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));
        
        if (!friendship.getRecipientId().equals(command.playerId().id())) {
            throw new IllegalArgumentException("Only the recipient can reject the friend request");
        }
        
        friendship.reject();
        
        saveFriendshipPorts.forEach(port -> port.saveFriendship(friendship));
        
        friendship.commitEvents();
    }
}
