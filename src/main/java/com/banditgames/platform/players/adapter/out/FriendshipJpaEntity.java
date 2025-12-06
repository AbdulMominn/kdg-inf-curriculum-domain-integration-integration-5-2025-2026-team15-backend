package com.banditgames.platform.players.adapter.out;

import com.banditgames.platform.players.domain.FriendshipStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "friendships")
@Getter
@Setter
public class FriendshipJpaEntity {
    
    @Id
    private UUID id;
    
    @Column(nullable = false)
    private UUID requesterId;
    
    @Column(nullable = false)
    private UUID recipientId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FriendshipStatus status;
    
    @Column(nullable = false)
    private Instant createdAt;
    
    private Instant respondedAt;
}
