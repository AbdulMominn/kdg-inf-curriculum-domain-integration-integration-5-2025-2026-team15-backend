package com.banditgames.platform.players.adapter.out;

import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.FriendshipStatus;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.port.out.DeleteFriendshipPort;
import com.banditgames.platform.players.port.out.LoadFriendshipPort;
import com.banditgames.platform.players.port.out.SaveFriendshipPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class FriendshipJpaAdapter
    implements LoadFriendshipPort, SaveFriendshipPort, DeleteFriendshipPort {

    private final FriendshipJpaRepository friendshipRepository;

    public FriendshipJpaAdapter(FriendshipJpaRepository friendshipRepository) {
        this.friendshipRepository = friendshipRepository;
    }

    @Override
    public List<Friendship> loadAcceptedFriendships(PlayerId playerId) {
        return friendshipRepository
            .findByPlayerIdAndStatus(playerId.id(), FriendshipStatus.ACCEPTED)
            .stream()
            .map(this::toDomain)
            .toList();
    }

    @Override
    public List<Friendship> loadPendingFriendships(PlayerId playerId) {
        return friendshipRepository
            .findByPlayerIdAndStatus(playerId.id(), FriendshipStatus.PENDING)
            .stream()
            .map(this::toDomain)
            .toList();
    }

    @Override
    public Optional<Friendship> loadFriendship(UUID friendshipId) {
        return friendshipRepository.findById(friendshipId).map(this::toDomain);
    }

    @Override
    public Friendship saveFriendship(Friendship friendship) {
        FriendshipJpaEntity entity = toEntity(friendship);
        FriendshipJpaEntity saved = friendshipRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void deleteFriendship(UUID friendshipId) {
        friendshipRepository.deleteById(friendshipId);
    }

    private Friendship toDomain(FriendshipJpaEntity entity) {
        return Friendship.fromPersistence(
            entity.getId(),
            entity.getRequesterId(),
            entity.getRecipientId(),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getRespondedAt()
        );
    }

    private FriendshipJpaEntity toEntity(Friendship friendship) {
        FriendshipJpaEntity entity = new FriendshipJpaEntity();
        entity.setId(friendship.getId());
        entity.setRequesterId(friendship.getRequesterId());
        entity.setRecipientId(friendship.getRecipientId());
        entity.setStatus(friendship.getStatus());
        entity.setCreatedAt(friendship.getCreatedAt());
        entity.setRespondedAt(friendship.getRespondedAt());
        return entity;
    }
}
