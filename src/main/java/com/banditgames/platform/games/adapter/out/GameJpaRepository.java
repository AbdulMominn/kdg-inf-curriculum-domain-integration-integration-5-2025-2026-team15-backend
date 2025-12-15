package com.banditgames.platform.games.adapter.out;

import com.banditgames.platform.games.domain.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GameJpaRepository extends JpaRepository<GameJpaEntity, UUID> {
    Optional<GameJpaEntity> findByName(String name);
    List<GameJpaEntity> findByActive(boolean active);
    List<GameJpaEntity> findByGenre(Genre genre);
    List<GameJpaEntity> findByNameContainingIgnoreCase(String name);
}