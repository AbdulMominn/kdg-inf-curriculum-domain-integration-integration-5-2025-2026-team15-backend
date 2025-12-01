package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.MatchmakingRequest;
import com.banditgames.platform.lobby.domain.MatchmakingStatus;
import com.banditgames.platform.lobby.port.out.DeleteMatchmakingRequestPort;
import com.banditgames.platform.lobby.port.out.LoadMatchmakingRequestPort;
import com.banditgames.platform.lobby.port.out.SaveMatchmakingRequestPort;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class MatchmakingJpaAdapter implements LoadMatchmakingRequestPort, SaveMatchmakingRequestPort, DeleteMatchmakingRequestPort {

    private final MatchmakingRequestJpaRepository repository;

    public MatchmakingJpaAdapter(MatchmakingRequestJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<MatchmakingRequest> loadMatchmakingRequest(UUID requestId) {
        return repository.findById(requestId).map(this::toDomain);
    }

    @Override
    public Optional<MatchmakingRequest> loadPendingRequestByPlayer(UUID playerId) {
        return repository.findByPlayerIdAndStatus(playerId, MatchmakingStatus.PENDING)
            .map(this::toDomain);
    }

    @Override
    public List<MatchmakingRequest> loadPendingRequestsByGame(UUID gameId) {
        return repository.findByGameIdAndStatus(gameId, MatchmakingStatus.PENDING)
            .stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<MatchmakingRequest> loadRequestsByStatus(MatchmakingStatus status) {
        return repository.findByStatus(status).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public List<MatchmakingRequest> loadExpiredPendingRequests() {
        return repository.findExpiredPendingRequests(Instant.now()).stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    @Override
    public MatchmakingRequest saveMatchmakingRequest(MatchmakingRequest request) {
        MatchmakingRequestJpaEntity entity = toEntity(request);
        MatchmakingRequestJpaEntity saved = repository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void deleteMatchmakingRequest(UUID requestId) {
        repository.deleteById(requestId);
    }

    @Override
    public int deleteExpiredRequests() {
        Instant cutoff = Instant.now().minus(1, ChronoUnit.HOURS);
        return repository.deleteOldCompletedRequests(cutoff);
    }

    private MatchmakingRequest toDomain(MatchmakingRequestJpaEntity entity) {
        return new MatchmakingRequest(
            entity.getId(),
            entity.getPlayerId(),
            entity.getGameId(),
            entity.getPreferredSkillLevel(),
            entity.getCreatedAt(),
            entity.getExpiresAt(),
            entity.getStatus(),
            entity.getMatchedLobbyId()
        );
    }

    private MatchmakingRequestJpaEntity toEntity(MatchmakingRequest request) {
        MatchmakingRequestJpaEntity entity = new MatchmakingRequestJpaEntity();
        entity.setId(request.getId());
        entity.setPlayerId(request.getPlayerId());
        entity.setGameId(request.getGameId());
        entity.setPreferredSkillLevel(request.getPreferredSkillLevel());
        entity.setStatus(request.getStatus());
        entity.setMatchedLobbyId(request.getMatchedLobbyId());
        entity.setCreatedAt(request.getCreatedAt());
        entity.setExpiresAt(request.getExpiresAt());
        return entity;
    }
}