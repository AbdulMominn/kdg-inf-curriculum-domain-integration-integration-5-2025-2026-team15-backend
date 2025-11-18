package com.banditgames.platform.players.port.out;

import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoadPlayerPort {
    Optional<Player> loadPlayer(PlayerId playerId);
    Optional<Player> loadPlayerByUsername(String username);
    Optional<Player> loadPlayerByEmail(String email);
    List<Player> loadAllPlayers();
}