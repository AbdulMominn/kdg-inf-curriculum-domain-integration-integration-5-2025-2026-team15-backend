package com.banditgames.platform.lobby.adapter.in.messaging;

import com.banditgames.platform.common.events.LobbyInviteNotificationAcceptedEvent;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.port.in.JoinLobbyCommand;
import com.banditgames.platform.lobby.port.in.JoinLobbyUseCase;
import com.banditgames.platform.players.domain.PlayerId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LobbyInviteEventListener {
    
    private static final Logger log = LoggerFactory.getLogger(LobbyInviteEventListener.class);
    
    private final JoinLobbyUseCase joinLobbyUseCase;
    
    public LobbyInviteEventListener(JoinLobbyUseCase joinLobbyUseCase) {
        this.joinLobbyUseCase = joinLobbyUseCase;
    }
    
    @EventListener
    public void handleLobbyInviteNotificationAccepted(LobbyInviteNotificationAcceptedEvent event) {
        log.info("Handling LobbyInviteNotificationAcceptedEvent for lobbyId: {}, inviteeId: {}", 
                 event.lobbyId(), event.inviteeId());
        
        try {
            JoinLobbyCommand command = new JoinLobbyCommand(
                new LobbyId(event.lobbyId()),
                new PlayerId(event.inviteeId()),
                event.inviteeDisplayName(),
                null // No password needed for invited players
            );
            
            joinLobbyUseCase.joinLobby(command);
            log.info("Successfully auto-joined lobby: {} for player: {}", event.lobbyId(), event.inviteeId());
        } catch (Exception e) {
            log.error("Error auto-joining lobby for inviteeId: {}, lobbyId: {}", 
                     event.inviteeId(), event.lobbyId(), e);
            throw e;
        }
    }
}
