package com.banditgames.platform.notifications.adapter.in.messaging;

import com.banditgames.platform.common.events.FriendRequestAcceptedEvent;
import com.banditgames.platform.common.events.FriendRequestSentEvent;
import com.banditgames.platform.common.events.LobbyInviteSentEvent;
import com.banditgames.platform.notifications.domain.NotificationType;
import com.banditgames.platform.notifications.port.in.SendNotificationCommand;
import com.banditgames.platform.notifications.port.in.SendNotificationUseCase;
import com.banditgames.platform.players.domain.PlayerId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationEventListener {
    
    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);
    
    private final SendNotificationUseCase sendNotificationUseCase;
    
    public NotificationEventListener(SendNotificationUseCase sendNotificationUseCase) {
        this.sendNotificationUseCase = sendNotificationUseCase;
    }
    
    @EventListener
    public void handleFriendRequestSent(FriendRequestSentEvent event) {
        log.info("Handling FriendRequestSentEvent for recipient: {}", event.recipientId());
        
        try {
            sendNotificationUseCase.sendNotification(new SendNotificationCommand(
                new PlayerId(event.recipientId()),
                NotificationType.FRIEND_REQUEST,
                "Friend Request",
                "You have a new friend request",
                new PlayerId(event.requesterId()),
                Map.of("friendshipId", event.friendshipId()),
                7 * 24 * 60
            ));
        } catch (Exception e) {
            log.error("Error sending friend request notification", e);
            throw e;
        }
    }
    
    @EventListener
    public void handleFriendRequestAccepted(FriendRequestAcceptedEvent event) {
        log.info("Handling FriendRequestAcceptedEvent for requester: {}", event.requesterId());
        
        try {
            sendNotificationUseCase.sendNotification(new SendNotificationCommand(
                new PlayerId(event.requesterId()),
                NotificationType.FRIEND_REQUEST_ACCEPTED,
                "Friend Request Accepted",
                "Your friend request was accepted",
                new PlayerId(event.recipientId()),
                Map.of("friendshipId", event.friendshipId()),
                7 * 24 * 60
            ));
        } catch (Exception e) {
            log.error("Error sending friend request accepted notification", e);
            throw e;
        }
    }
    
    @EventListener
    public void handleLobbyInviteSent(LobbyInviteSentEvent event) {
        log.info("Handling LobbyInviteSentEvent for invitee: {}", event.inviteeId());
        
        try {
            sendNotificationUseCase.sendNotification(new SendNotificationCommand(
                new PlayerId(event.inviteeId()),
                NotificationType.LOBBY_INVITE,
                "Lobby Invitation",
                "You've been invited to join a lobby",
                new PlayerId(event.inviterId()),
                Map.of("lobbyId", event.lobbyId()),
                30
            ));
        } catch (Exception e) {
            log.error("Error sending lobby invite notification", e);
            throw e;
        }
    }
}
