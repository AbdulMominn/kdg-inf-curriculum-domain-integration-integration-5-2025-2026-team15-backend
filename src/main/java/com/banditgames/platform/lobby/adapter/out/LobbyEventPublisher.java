package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class LobbyEventPublisher implements SaveLobbyPort {
    
    private final ApplicationEventPublisher applicationEventPublisher;
    
    public LobbyEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
    
    @Override
    public Lobby saveLobby(Lobby lobby) {
        lobby.getUncommittedEvents().forEach(applicationEventPublisher::publishEvent);
        return lobby;
    }
}
