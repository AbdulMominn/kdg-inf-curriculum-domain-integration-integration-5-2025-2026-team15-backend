package com.banditgames.platform.players.adapter.out;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.port.out.SaveFriendshipPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class FriendshipEventPublisher implements SaveFriendshipPort {
    
    private final ApplicationEventPublisher applicationEventPublisher;
    
    public FriendshipEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
    
    @Override
    public Friendship saveFriendship(Friendship friendship) {
        friendship.getUncommittedEvents().forEach(applicationEventPublisher::publishEvent);
        return friendship;
    }
}
