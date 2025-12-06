package com.banditgames.platform.players.adapter.out;

import com.banditgames.platform.players.domain.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface FriendshipJpaRepository extends JpaRepository<FriendshipJpaEntity, UUID> {
    
    @Query("SELECT f FROM FriendshipJpaEntity f WHERE " +
           "(f.requesterId = :playerId OR f.recipientId = :playerId) " +
           "AND f.status = :status")
    List<FriendshipJpaEntity> findByPlayerIdAndStatus(
        @Param("playerId") UUID playerId, 
        @Param("status") FriendshipStatus status
    );
}
