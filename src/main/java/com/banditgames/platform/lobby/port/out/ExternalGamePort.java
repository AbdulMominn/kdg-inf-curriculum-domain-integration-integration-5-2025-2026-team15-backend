package com.banditgames.platform.lobby.port.out;

import java.util.UUID;

public interface ExternalGamePort {
    
    /**
     * Creates a new game instance in the external game system.
     * @param gameId Platform game ID to determine which game to create
     * @return External game ID assigned by the external system
     */
    String createExternalGame(UUID gameId);
    
    /**
     * Updates player information in the external game.
     * @param externalGameId External game ID
     * @param whitePlayerId Platform player ID for white/first player
     * @param whitePlayerName Display name for white player
     * @param blackPlayerId Platform player ID for black/second player
     * @param blackPlayerName Display name for black player
     */
    void updatePlayerInfo(String externalGameId, UUID whitePlayerId, String whitePlayerName,
                          UUID blackPlayerId, String blackPlayerName);
    
    /**
     * Registers the game with the platform and gets the frontend URL.
     * @param externalGameId External game ID
     * @param platformCallbackUrl URL for the external game to call back to platform
     * @return Frontend URL where players can access the game
     */
    String registerAndGetGameUrl(String externalGameId, String platformCallbackUrl);
}