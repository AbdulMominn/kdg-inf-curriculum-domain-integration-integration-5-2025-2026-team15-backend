package com.banditgames.platform.players.adapter.out;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlayerAchievementJpaRepository extends JpaRepository<PlayerAchievementJpaEntity, UUID> {
    List<PlayerAchievementJpaEntity> findByPlayerId(UUID playerId);
    List<PlayerAchievementJpaEntity> findByPlayerIdAndGameId(UUID playerId, UUID gameId);
    boolean existsByPlayerIdAndGameIdAndAchievementType(UUID playerId, UUID gameId, String achievementType);
}