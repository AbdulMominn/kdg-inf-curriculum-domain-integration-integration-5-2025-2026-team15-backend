package com.banditgames.platform.notifications.adapter.out.persistence;

import com.banditgames.platform.notifications.domain.NotificationStatus;
import com.banditgames.platform.notifications.domain.NotificationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Getter
@Setter
public class NotificationJpaEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false)
    private UUID recipientId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationType type;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(length = 1000)
    private String message;
    
    private UUID actorId;
    
    @Column(length = 500)
    private String metadataJson;
    
    @Column(nullable = false)
    private Instant createdAt;
    
    private Instant expiresAt;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationStatus status;
    
    private Instant deliveredAt;
    
    private Instant readAt;
    
    private Instant actionedAt;
}
