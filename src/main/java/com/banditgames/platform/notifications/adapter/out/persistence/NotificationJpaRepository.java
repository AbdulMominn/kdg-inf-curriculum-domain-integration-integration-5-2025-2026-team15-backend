package com.banditgames.platform.notifications.adapter.out.persistence;

import com.banditgames.platform.notifications.domain.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {
    
    List<NotificationJpaEntity> findByRecipientIdOrderByCreatedAtDesc(UUID recipientId);
    
    @Query("SELECT n FROM NotificationJpaEntity n WHERE n.recipientId = :recipientId " +
           "AND n.status NOT IN (:excludedStatuses) ORDER BY n.createdAt DESC")
    List<NotificationJpaEntity> findUnreadByRecipientId(
        @Param("recipientId") UUID recipientId,
        @Param("excludedStatuses") List<NotificationStatus> excludedStatuses
    );
}
