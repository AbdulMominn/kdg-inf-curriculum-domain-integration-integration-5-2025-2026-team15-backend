package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.port.in.GetPlayerFriendsUseCase;
import com.banditgames.platform.players.port.out.LoadFriendshipPort;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class GetPlayerFriendsUseCaseImpl implements GetPlayerFriendsUseCase {
    
    private final LoadFriendshipPort loadFriendshipPort;
    private final LoadPlayerPort loadPlayerPort;
    
    public GetPlayerFriendsUseCaseImpl(LoadFriendshipPort loadFriendshipPort, LoadPlayerPort loadPlayerPort) {
        this.loadFriendshipPort = loadFriendshipPort;
        this.loadPlayerPort = loadPlayerPort;
    }
    
    @Override
    public List<Player> getPlayerFriends(PlayerId playerId) {
        List<Friendship> friendships = loadFriendshipPort.loadAcceptedFriendships(playerId);
        
        List<Player> friends = new ArrayList<>();
        for (Friendship friendship : friendships) {
            UUID friendId = friendship.getRequesterId().equals(playerId.id()) 
                ? friendship.getRecipientId() 
                : friendship.getRequesterId();
            
            loadPlayerPort.loadPlayer(new PlayerId(friendId))
                .ifPresent(friends::add);
        }
        
        return friends;
    }
}
