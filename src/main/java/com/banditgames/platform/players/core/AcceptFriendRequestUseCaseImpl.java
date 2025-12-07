package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.port.in.AcceptFriendRequestCommand;
import com.banditgames.platform.players.port.in.AcceptFriendRequestUseCase;
import com.banditgames.platform.players.port.out.LoadFriendshipPort;
import com.banditgames.platform.players.port.out.SaveFriendshipPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AcceptFriendRequestUseCaseImpl implements AcceptFriendRequestUseCase {
    
    private final LoadFriendshipPort loadFriendshipPort;
    private final List<SaveFriendshipPort> saveFriendshipPorts;
    
    public AcceptFriendRequestUseCaseImpl(LoadFriendshipPort loadFriendshipPort,
                                         List<SaveFriendshipPort> saveFriendshipPorts) {
        this.loadFriendshipPort = loadFriendshipPort;
        this.saveFriendshipPorts = saveFriendshipPorts;
    }
    
    @Override
    @Transactional
    public void acceptFriendRequest(AcceptFriendRequestCommand command) {
        Friendship friendship = loadFriendshipPort.loadFriendship(command.friendshipId())
            .orElseThrow(() -> new IllegalArgumentException("Friendship not found"));
        
        friendship.accept(command.playerId().id());
        
        saveFriendshipPorts.forEach(port -> port.saveFriendship(friendship));
        
        friendship.commitEvents();
    }
}
