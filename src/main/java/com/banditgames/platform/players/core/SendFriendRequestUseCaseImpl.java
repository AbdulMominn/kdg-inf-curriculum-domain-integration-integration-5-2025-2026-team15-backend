package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.port.in.SendFriendRequestCommand;
import com.banditgames.platform.players.port.in.SendFriendRequestUseCase;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import com.banditgames.platform.players.port.out.SaveFriendshipPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SendFriendRequestUseCaseImpl implements SendFriendRequestUseCase {
    
    private final LoadPlayerPort loadPlayerPort;
    private final List<SaveFriendshipPort> saveFriendshipPorts;
    
    public SendFriendRequestUseCaseImpl(LoadPlayerPort loadPlayerPort, 
                                       List<SaveFriendshipPort> saveFriendshipPorts) {
        this.loadPlayerPort = loadPlayerPort;
        this.saveFriendshipPorts = saveFriendshipPorts;
    }
    
    @Override
    @Transactional
    public UUID sendFriendRequest(SendFriendRequestCommand command) {
        Player requester = loadPlayerPort.loadPlayer(command.requesterId())
            .orElseThrow(() -> new IllegalArgumentException("Requester player not found"));
        
        Player recipient = loadPlayerPort.loadPlayer(command.recipientId())
            .orElseThrow(() -> new IllegalArgumentException("Recipient player not found"));
        
        Friendship friendship = Friendship.request(
            command.requesterId().id(),
            command.recipientId().id()
        );
        
        saveFriendshipPorts.forEach(port -> port.saveFriendship(friendship));
        
        friendship.commitEvents();
        
        return friendship.getId();
    }
}
