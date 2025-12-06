package com.banditgames.platform.lobby.port.out;

import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.List;
import java.util.Map;

public interface GameServicePort {
    
    String createGameSession(String gameServiceUrl, String sessionId, List<LobbyParticipant> participants, String mappingStrategy);
    
    void updatePlayerInfo(String gameServiceUrl, String sessionId, Map<PlayerId, String> playerInfo);
    
    Map<String, Object> getGameSession(String gameServiceUrl, String sessionId);
}
