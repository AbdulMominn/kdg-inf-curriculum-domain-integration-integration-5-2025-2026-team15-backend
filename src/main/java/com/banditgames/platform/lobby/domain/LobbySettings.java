package com.banditgames.platform.lobby.domain;

import com.banditgames.platform.common.domain.SkillLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LobbySettings {
    private final boolean isPublic;
    private final String passwordHash;
    private final int maxPlayers;
    private final boolean aiOpponentEnabled;
    private final SkillLevel aiDifficulty;
    
    public static LobbySettings publicLobby(int maxPlayers) {
        return new LobbySettings(true, null, maxPlayers, false, null);
    }
    
    public static LobbySettings privateLobby(String passwordHash, int maxPlayers) {
        return new LobbySettings(false, passwordHash, maxPlayers, false, null);
    }
    
    public static LobbySettings withAiOpponent(int maxPlayers, SkillLevel aiDifficulty) {
        return new LobbySettings(true, null, maxPlayers, true, aiDifficulty);
    }
    
    public boolean hasPassword() {
        return passwordHash != null && !passwordHash.isEmpty();
    }
    
    public boolean verifyPassword(String hashedPassword) {
        if (!hasPassword()) {
            return true;
        }
        return passwordHash.equals(hashedPassword);
    }
}
