package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.*;
import com.banditgames.platform.lobby.port.out.DeleteLobbyPort;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class LobbyJpaAdapter implements LoadLobbyPort, SaveLobbyPort, DeleteLobbyPort {

    private static final List<LobbyStatus> ACTIVE_STATUSES = List.of(
        LobbyStatus.WAITING_FOR_PLAYERS,
        LobbyStatus.STARTING,
        LobbyStatus.IN_PROGRESS
    );

    private final LobbyJpaRepository repository;

    public LobbyJpaAdapter(LobbyJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Lobby> loadLobby(LobbyId lobbyId) {
        return repository.findById(lobbyId.id()).map(this::toDomain);
    }

    @Override
    public Optional<Lobby> loadLobbyByExternalGameId(String externalGameId) {
        return repository.findByExternalGameId(externalGameId).map(this::toDomain);
    }

    @Override
    public List<Lobby> loadLobbiesByGame(UUID gameId) {
        return repository.findByGameId(gameId).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Lobby> loadPublicLobbiesByGame(UUID gameId) {
        return repository.findByGameIdAndIsPublicTrueAndStatus(gameId, LobbyStatus.WAITING_FOR_PLAYERS)
            .stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<Lobby> loadLobbiesByStatus(LobbyStatus status) {
        return repository.findByStatus(status).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public Optional<Lobby> loadPlayerActiveLobby(UUID playerId) {
        return repository.findByPlayerIdAndStatusIn(playerId, ACTIVE_STATUSES)
            .stream()
            .findFirst()
            .map(this::toDomain);
    }

    @Override
    public List<Lobby> loadPlayerLobbyHistory(UUID playerId) {
        return repository.findByPlayerIdOrderByCreatedAtDesc(playerId).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public boolean isPlayerInAnyActiveLobby(UUID playerId) {
        return repository.existsByPlayerIdAndStatusIn(playerId, ACTIVE_STATUSES);
    }

    @Override
    public Lobby saveLobby(Lobby lobby) {
        LobbyJpaEntity entity = toEntity(lobby);
        LobbyJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void deleteLobby(LobbyId lobbyId) {
        repository.deleteById(lobbyId.id());
    }

    @Override
    public int deleteExpiredLobbies() {
        //todo this later
        return 0;
    }

    private Lobby toDomain(LobbyJpaEntity entity) {
        List<LobbyParticipant> participants = entity.getParticipants().stream()
            .map(this::toDomain)
            .collect(Collectors.toList());

        LobbySettings settings = LobbySettings.reconstruct(
            entity.isPublic(),
            entity.getPasswordHash(),
            entity.isAllowSpectators(),
            entity.isUseAiOpponent(),
            entity.getAiDifficulty()
        );

        return new Lobby(
            new LobbyId(entity.getId()),
            entity.getGameId(),
            entity.getHostPlayerId(),
            entity.getMaxPlayers(),
            settings,
            participants,
            entity.getStatus(),
            entity.getExternalGameId(),
            entity.getExternalGameUrl(),
            entity.getCreatedAt(),
            entity.getStartedAt(),
            entity.getEndedAt(),
            entity.getWinningPlayerId()
        );
    }

    private LobbyParticipant toDomain(LobbyParticipantJpaEntity entity) {
        return new LobbyParticipant(
            entity.getId(),
            entity.getPlayerId(),
            entity.getDisplayName(),
            entity.getTeamAssignment(),
            entity.getJoinedAt(),
            entity.isHost(),
            entity.isReady(),
            entity.getResult()
        );
    }

    private LobbyJpaEntity toEntity(Lobby lobby) {
        LobbyJpaEntity entity = new LobbyJpaEntity();
        entity.setId(lobby.getId().id());
        entity.setGameId(lobby.getGameId());
        entity.setHostPlayerId(lobby.getHostPlayerId());
        entity.setMaxPlayers(lobby.getMaxPlayers());
        entity.setStatus(lobby.getStatus());
        entity.setPublic(lobby.getSettings().isPublic());
        entity.setPasswordHash(lobby.getSettings().getPasswordHash());
        entity.setAllowSpectators(lobby.getSettings().isAllowSpectators());
        entity.setUseAiOpponent(lobby.getSettings().isUseAiOpponent());
        entity.setAiDifficulty(lobby.getSettings().getAiDifficulty());
        entity.setExternalGameId(lobby.getExternalGameId());
        entity.setExternalGameUrl(lobby.getExternalGameUrl());
        entity.setCreatedAt(lobby.getCreatedAt());
        entity.setStartedAt(lobby.getStartedAt());
        entity.setEndedAt(lobby.getEndedAt());
        entity.setWinningPlayerId(lobby.getWinningPlayerId());

        List<LobbyParticipantJpaEntity> participantEntities = lobby.getParticipants().stream()
            .map(p -> toEntity(p, entity))
            .collect(Collectors.toList());
        entity.setParticipants(participantEntities);

        return entity;
    }

    private LobbyParticipantJpaEntity toEntity(LobbyParticipant participant, LobbyJpaEntity lobby) {
        LobbyParticipantJpaEntity entity = new LobbyParticipantJpaEntity();
        entity.setId(participant.getId());
        entity.setLobby(lobby);
        entity.setPlayerId(participant.getPlayerId());
        entity.setDisplayName(participant.getDisplayName());
        entity.setTeamAssignment(participant.getTeamAssignment());
        entity.setHost(participant.isHost());
        entity.setReady(participant.isReady());
        entity.setResult(participant.getResult());
        entity.setJoinedAt(participant.getJoinedAt());
        return entity;
    }
}