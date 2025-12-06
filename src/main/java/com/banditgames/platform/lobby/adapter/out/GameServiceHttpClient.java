package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.adapter.out.dto.CreateGameSessionRequest;
import com.banditgames.platform.lobby.adapter.out.dto.CreateGameSessionResponse;
import com.banditgames.platform.lobby.adapter.out.dto.GameSessionDetailsResponse;
import com.banditgames.platform.lobby.adapter.out.dto.UpdatePlayerInfoRequest;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.banditgames.platform.lobby.port.out.GameServicePort;
import com.banditgames.platform.players.domain.PlayerId;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class GameServiceHttpClient implements GameServicePort {
    
    private final RestClient restClient;
    
    public GameServiceHttpClient(RestClient restClient) {
        this.restClient = restClient;
    }
    
    @Override
    public String createGameSession(String gameServiceUrl, String sessionId, List<LobbyParticipant> participants, String mappingStrategy) {
        Object requestBody = buildPlayerMappingRequest(sessionId, participants, mappingStrategy);
        
        CreateGameSessionResponse response = restClient.post()
            .uri(gameServiceUrl + "/api/games/{gameId}", sessionId)
            .body(requestBody)
            .retrieve()
            .body(CreateGameSessionResponse.class);
        
        if (response == null || response.data() == null) {
            throw new IllegalStateException("Failed to create game session: no response from game service");
        }
        
        return response.data().gameId();
    }
    
    private Object buildPlayerMappingRequest(String sessionId, List<LobbyParticipant> participants, String mappingStrategy) {
        return switch (mappingStrategy.toUpperCase()) {
            case "CHESS" -> buildChessMapping(participants);
            case "TEAMS" -> buildTeamsMapping(sessionId, participants);
            case "INDEXED" -> buildIndexedMapping(sessionId, participants);
            default -> buildGenericMapping(sessionId, participants);
        };
    }
    
    private Map<String, Object> buildChessMapping(List<LobbyParticipant> participants) {
        if (participants.size() != 2) {
            throw new IllegalArgumentException("Chess mapping requires exactly 2 players");
        }
        
        var player1 = participants.get(0);
        var player2 = participants.get(1);
        
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("whitePlayerId", player1.getPlayerId().id().toString());
        request.put("whitePlayerName", player1.getDisplayName());
        request.put("blackPlayerId", player2.getPlayerId().id().toString());
        request.put("blackPlayerName", player2.getDisplayName());
        return request;
    }
    
    private Map<String, Object> buildTeamsMapping(String sessionId, List<LobbyParticipant> participants) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("sessionId", sessionId);
        
        Map<String, List<Map<String, String>>> teams = new LinkedHashMap<>();
        for (var participant : participants) {
            String team = participant.getTeamAssignment() != null ? participant.getTeamAssignment() : "default";
            teams.computeIfAbsent(team, k -> new ArrayList<>());
            
            Map<String, String> player = new LinkedHashMap<>();
            player.put("playerId", participant.getPlayerId().id().toString());
            player.put("playerName", participant.getDisplayName());
            teams.get(team).add(player);
        }
        request.put("teams", teams);
        return request;
    }
    
    private Map<String, Object> buildIndexedMapping(String sessionId, List<LobbyParticipant> participants) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("sessionId", sessionId);
        
        List<Map<String, String>> players = new ArrayList<>();
        int index = 1;
        for (var participant : participants) {
            Map<String, String> player = new LinkedHashMap<>();
            player.put("playerId", participant.getPlayerId().id().toString());
            player.put("playerName", participant.getDisplayName());
            player.put("playerIndex", String.valueOf(index++));
            if (participant.getTeamAssignment() != null) {
                player.put("team", participant.getTeamAssignment());
            }
            players.add(player);
        }
        request.put("players", players);
        return request;
    }
    
    private Map<String, Object> buildGenericMapping(String sessionId, List<LobbyParticipant> participants) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("sessionId", sessionId);
        
        Map<String, String> players = new LinkedHashMap<>();
        for (var participant : participants) {
            players.put(participant.getPlayerId().id().toString(), participant.getDisplayName());
        }
        request.put("players", players);
        return request;
    }
    
    @Override
    public void updatePlayerInfo(String gameServiceUrl, String sessionId, Map<PlayerId, String> playerInfo) {
        Map<String, String> players = playerInfo.entrySet().stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey().id().toString(),
                Map.Entry::getValue
            ));
        
        UpdatePlayerInfoRequest request = new UpdatePlayerInfoRequest(players);
        
        restClient.put()
            .uri(gameServiceUrl + "/api/games", sessionId)
            .body(request)
            .retrieve()
            .toBodilessEntity();
    }
    
    @Override
    public Map<String, Object> getGameSession(String gameServiceUrl, String sessionId) {
        GameSessionDetailsResponse response = restClient.get()
            .uri(gameServiceUrl + "/api/games", sessionId)
            .retrieve()
            .body(GameSessionDetailsResponse.class);
        
        if (response == null) {
            throw new IllegalStateException("Failed to get game session: no response from game service");
        }
        
        return Map.of(
            "sessionId", response.sessionId(),
            "status", response.status(),
            "players", response.players(),
            "gameUrl", response.gameUrl()
        );
    }
}
