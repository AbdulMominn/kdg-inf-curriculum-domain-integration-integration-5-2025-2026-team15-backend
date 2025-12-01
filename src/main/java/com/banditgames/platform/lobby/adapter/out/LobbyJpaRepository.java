package com.banditgames.platform.lobby.adapter.out;

import com.banditgames.platform.lobby.domain.LobbyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LobbyJpaRepository extends JpaRepository<LobbyJpaEntity, UUID> {

    Optional<LobbyJpaEntity> findByExternalGameId(String externalGameId);

    List<LobbyJpaEntity> findByGameId(UUID gameId);

    List<LobbyJpaEntity> findByGameIdAndIsPublicTrueAndStatus(UUID gameId, LobbyStatus status);

    List<LobbyJpaEntity> findByStatus(LobbyStatus status);

    @Query("SELECT l FROM LobbyJpaEntity l JOIN l.participants p WHERE p.playerId = :playerId AND l.status IN :statuses")
    List<LobbyJpaEntity> findByPlayerIdAndStatusIn(@Param("playerId") UUID playerId, 
                                                    @Param("statuses") List<LobbyStatus> statuses);

    @Query("SELECT l FROM LobbyJpaEntity l JOIN l.participants p WHERE p.playerId = :playerId ORDER BY l.createdAt DESC")
    List<LobbyJpaEntity> findByPlayerIdOrderByCreatedAtDesc(@Param("playerId") UUID playerId);

    @Query("SELECT COUNT(l) > 0 FROM LobbyJpaEntity l JOIN l.participants p WHERE p.playerId = :playerId AND l.status IN :statuses")
    boolean existsByPlayerIdAndStatusIn(@Param("playerId") UUID playerId, 
                                        @Param("statuses") List<LobbyStatus> statuses);
}