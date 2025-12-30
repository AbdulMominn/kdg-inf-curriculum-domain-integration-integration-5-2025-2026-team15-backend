package com.banditgames.platform.lobby.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LobbyJpaRepository extends JpaRepository<LobbyJpaEntity, UUID> {
    
    @Query("SELECT l FROM LobbyJpaEntity l JOIN l.participants p WHERE p.playerId = :playerId AND l.status IN ('WAITING', 'READY')")
    Optional<LobbyJpaEntity> findActiveByPlayerId(UUID playerId);
    
    @Query("SELECT l FROM LobbyJpaEntity l WHERE l.gameId = :gameId AND l.isPublic = true AND l.status = 'WAITING'")
    List<LobbyJpaEntity> findPublicByGameId(UUID gameId);
    
    Optional<LobbyJpaEntity> findByGameSessionId(String gameSessionId);
}
