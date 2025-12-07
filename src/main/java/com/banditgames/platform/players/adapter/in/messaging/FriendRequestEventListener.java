package com.banditgames.platform.players.adapter.in.messaging;

import com.banditgames.platform.common.events.FriendRequestNotificationAcceptedEvent;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.port.in.AcceptFriendRequestCommand;
import com.banditgames.platform.players.port.in.AcceptFriendRequestUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class FriendRequestEventListener {
    
    private static final Logger log = LoggerFactory.getLogger(FriendRequestEventListener.class);
    
    private final AcceptFriendRequestUseCase acceptFriendRequestUseCase;
    
    public FriendRequestEventListener(AcceptFriendRequestUseCase acceptFriendRequestUseCase) {
        this.acceptFriendRequestUseCase = acceptFriendRequestUseCase;
    }
    
    @EventListener
    public void handleFriendRequestNotificationAccepted(FriendRequestNotificationAcceptedEvent event) {
        log.info("Handling FriendRequestNotificationAcceptedEvent for friendshipId: {}, recipientId: {}", 
                 event.friendshipId(), event.recipientId());
        
        try {
            AcceptFriendRequestCommand command = new AcceptFriendRequestCommand(
                event.friendshipId(),
                new PlayerId(event.recipientId())
            );
            
            acceptFriendRequestUseCase.acceptFriendRequest(command);
            log.info("Successfully auto-accepted friendship: {}", event.friendshipId());
        } catch (Exception e) {
            log.error("Error auto-accepting friend request for friendshipId: {}", event.friendshipId(), e);
            throw e;
        }
    }
}
