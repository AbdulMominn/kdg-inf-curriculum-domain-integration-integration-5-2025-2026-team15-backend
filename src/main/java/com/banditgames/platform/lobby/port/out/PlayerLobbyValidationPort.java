package com.banditgames.platform.lobby.port.out;

import java.util.Optional;
import java.util.UUID;

public interface PlayerLobbyValidationPort {
    
    /**
     * Checks if a player exists in the platform.
     */
    boolean playerExists(UUID playerId);
    
    /**
     * Gets the display name for a player.
     */
    Optional<String> getPlayerDisplayName(UUID playerId);
    
    /**
     * Checks if two players are friends (for private lobby invites).
     */
    boolean arePlayersFriends(UUID playerId1, UUID playerId2);
}