package com.banditgames.platform.lobby.port.out;

import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.MatchmakingRequest;

import java.util.UUID;

public interface LobbyEventPublisherPort {
    
    void publishLobbyCreated(Lobby lobby);
    
    void publishPlayerJoined(Lobby lobby, UUID playerId);
    
    void publishPlayerLeft(Lobby lobby, UUID playerId);
    
    void publishPlayerReadyChanged(Lobby lobby, UUID playerId, boolean ready);
    
    void publishGameStarted(Lobby lobby);
    
    void publishGameEnded(Lobby lobby);
    
    void publishLobbyCanceled(Lobby lobby);
    
    void publishMatchFound(MatchmakingRequest request1, MatchmakingRequest request2, Lobby lobby);
    
    void publishLobbyInvitation(UUID lobbyId, UUID invitedPlayerId, UUID invitingPlayerId);
}