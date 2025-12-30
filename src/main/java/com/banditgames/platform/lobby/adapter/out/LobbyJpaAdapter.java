package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.common.domain.SkillLevel;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.lobby.domain.*;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import com.banditgames.platform.players.domain.PlayerId;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class LobbyJpaAdapter implements LoadLobbyPort, SaveLobbyPort {
    
    private final LobbyJpaRepository repository;
    
    public LobbyJpaAdapter(LobbyJpaRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public Optional<Lobby> loadLobby(LobbyId lobbyId) {
        return repository.findById(lobbyId.id())
            .map(this::toDomain);
    }
    
    @Override
    public Optional<Lobby> loadLobbyByPlayer(PlayerId playerId) {
        return repository.findActiveByPlayerId(playerId.id())
            .map(this::toDomain);
    }
    
    @Override
    public List<Lobby> loadPublicLobbiesByGame(GameId gameId) {
        return repository.findPublicByGameId(gameId.id()).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
    
    @Override
    public Optional<Lobby> loadLobbyByGameSessionId(String gameSessionId) {
        return repository.findByGameSessionId(gameSessionId)
            .map(this::toDomain);
    }
    
    @Override
    public Lobby saveLobby(Lobby lobby) {
        LobbyJpaEntity entity = toEntity(lobby);
        repository.save(entity);
        return lobby;
    }
    
    private Lobby toDomain(LobbyJpaEntity entity) {
        List<LobbyParticipant> participants = entity.getParticipants().stream()
            .map(p -> new LobbyParticipant(
                new PlayerId(p.getPlayerId()),
                p.getDisplayName(),
                p.getTeamAssignment()
            ))
            .collect(Collectors.toList());
        
        for (int i = 0; i < entity.getParticipants().size(); i++) {
            participants.get(i).setReady(entity.getParticipants().get(i).isReady());
        }
        
        LobbySettings settings = new LobbySettings(
            entity.isPublic(),
            entity.getPasswordHash(),
            entity.getMaxPlayers(),
            entity.isAiOpponentEnabled(),
            entity.getAiDifficulty() != null ? SkillLevel.valueOf(entity.getAiDifficulty()) : null,
            entity.getGameOptions() != null ? entity.getGameOptions() : new HashMap<>()
        );
        
        Map<PlayerId, String> playerGameUrls = null;
        if (entity.getPlayerGameUrls() != null) {
            playerGameUrls = entity.getPlayerGameUrls().entrySet().stream()
                .collect(Collectors.toMap(
                    e -> new PlayerId(UUID.fromString(e.getKey())),
                    Map.Entry::getValue
                ));
        }
        
        PlayerId winnerPlayerId = entity.getWinnerPlayerId() != null 
            ? new PlayerId(entity.getWinnerPlayerId()) 
            : null;
        
        return new Lobby(
            new LobbyId(entity.getId()),
            new GameId(entity.getGameId()),
            new PlayerId(entity.getHostPlayerId()),
            settings,
            participants,
            LobbyStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt(),
            entity.getExpiresAt(),
            entity.getGameSessionId(),
            playerGameUrls,
            winnerPlayerId
        );
    }
    
    private LobbyJpaEntity toEntity(Lobby lobby) {
        LobbyJpaEntity entity = new LobbyJpaEntity();
        entity.setId(lobby.getId().id());
        entity.setGameId(lobby.getGameId().id());
        entity.setHostPlayerId(lobby.getHostPlayerId().id());
        entity.setStatus(lobby.getStatus().name());
        entity.setPublic(lobby.getSettings().isPublic());
        entity.setPasswordHash(lobby.getSettings().getPasswordHash());
        entity.setMaxPlayers(lobby.getSettings().getMaxPlayers());
        entity.setAiOpponentEnabled(lobby.getSettings().isAiOpponentEnabled());
        entity.setAiDifficulty(lobby.getSettings().getAiDifficulty() != null 
            ? lobby.getSettings().getAiDifficulty().name() 
            : null);
        entity.setGameOptions(lobby.getSettings().getGameOptions());
        entity.setCreatedAt(lobby.getCreatedAt());
        entity.setExpiresAt(lobby.getExpiresAt());
        entity.setGameSessionId(lobby.getGameSessionId());
        
        // Map playerGameUrls
        if (lobby.getPlayerGameUrls() != null && !lobby.getPlayerGameUrls().isEmpty()) {
            Map<String, String> urlsMap = lobby.getPlayerGameUrls().entrySet().stream()
                .collect(Collectors.toMap(
                    e -> e.getKey().id().toString(),
                    Map.Entry::getValue
                ));
            entity.setPlayerGameUrls(urlsMap);
        }
        
        entity.setWinnerPlayerId(lobby.getWinnerPlayerId() != null 
            ? lobby.getWinnerPlayerId().id() 
            : null);
        
        entity.getParticipants().clear();
        for (LobbyParticipant participant : lobby.getParticipants()) {
            LobbyParticipantJpaEntity participantEntity = new LobbyParticipantJpaEntity();
            participantEntity.setId(UUID.randomUUID());
            participantEntity.setLobby(entity);
            participantEntity.setPlayerId(participant.getPlayerId().id());
            participantEntity.setDisplayName(participant.getDisplayName());
            participantEntity.setReady(participant.isReady());
            participantEntity.setTeamAssignment(participant.getTeamAssignment());
            participantEntity.setJoinedAt(participant.getJoinedAt());
            entity.getParticipants().add(participantEntity);
        }
        
        return entity;
    }
}
