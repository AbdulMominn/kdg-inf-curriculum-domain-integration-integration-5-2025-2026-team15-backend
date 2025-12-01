package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.MatchmakingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MatchmakingRequestJpaRepository extends JpaRepository<MatchmakingRequestJpaEntity, UUID> {

    Optional<MatchmakingRequestJpaEntity> findByPlayerIdAndStatus(UUID playerId, MatchmakingStatus status);

    List<MatchmakingRequestJpaEntity> findByGameIdAndStatus(UUID gameId, MatchmakingStatus status);

    List<MatchmakingRequestJpaEntity> findByStatus(MatchmakingStatus status);

    @Query("SELECT m FROM MatchmakingRequestJpaEntity m WHERE m.status = 'PENDING' AND m.expiresAt < :now")
    List<MatchmakingRequestJpaEntity> findExpiredPendingRequests(@Param("now") Instant now);

    @Modifying
    @Query("DELETE FROM MatchmakingRequestJpaEntity m WHERE m.status IN ('EXPIRED', 'CANCELED', 'MATCHED') AND m.expiresAt < :cutoff")
    int deleteOldCompletedRequests(@Param("cutoff") Instant cutoff);
}