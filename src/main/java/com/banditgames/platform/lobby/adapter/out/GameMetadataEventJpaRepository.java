package com.banditgames.platform.lobby.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GameMetadataEventJpaRepository extends JpaRepository<GameMetadataEventJpaEntity, UUID> {
    
    @Query("SELECT e FROM GameMetadataEventJpaEntity e WHERE e.gameId = :gameId ORDER BY e.eventPit ASC")
    List<GameMetadataEventJpaEntity> findByGameIdOrderByEventPitAsc(UUID gameId);
}
