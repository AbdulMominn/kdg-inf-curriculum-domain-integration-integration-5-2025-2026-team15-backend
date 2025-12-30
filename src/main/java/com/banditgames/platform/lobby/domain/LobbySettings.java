package com.banditgames.platform.lobby.domain;

import com.banditgames.platform.common.domain.SkillLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
@AllArgsConstructor
public class LobbySettings {
    private final boolean isPublic;
    private final String passwordHash;
    private final int maxPlayers;
    private final boolean aiOpponentEnabled;
    private final SkillLevel aiDifficulty;
    private final Map<String, Object> gameOptions;
    
    public LobbySettings(boolean isPublic, String passwordHash, int maxPlayers, 
                        boolean aiOpponentEnabled, SkillLevel aiDifficulty) {
        this(isPublic, passwordHash, maxPlayers, aiOpponentEnabled, aiDifficulty, new HashMap<>());
    }
    
    public static LobbySettings publicLobby(int maxPlayers) {
        return new LobbySettings(true, null, maxPlayers, false, null, new HashMap<>());
    }
    
    public static LobbySettings privateLobby(String passwordHash, int maxPlayers) {
        return new LobbySettings(false, passwordHash, maxPlayers, false, null, new HashMap<>());
    }
    
    public static LobbySettings withAiOpponent(int maxPlayers, SkillLevel aiDifficulty) {
        return new LobbySettings(true, null, maxPlayers, true, aiDifficulty, new HashMap<>());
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
