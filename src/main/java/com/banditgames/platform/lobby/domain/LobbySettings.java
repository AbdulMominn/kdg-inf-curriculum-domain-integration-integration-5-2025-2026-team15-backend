package com.banditgames.platform.lobby.domain;

import lombok.Getter;

@Getter
public class LobbySettings {
    private final boolean isPublic;
    private final String passwordHash;
    private final boolean allowSpectators;
    private final boolean useAiOpponent;
    private final AiDifficulty aiDifficulty;

    private LobbySettings(boolean isPublic, String passwordHash, boolean allowSpectators,
                         boolean useAiOpponent, AiDifficulty aiDifficulty) {
        this.isPublic = isPublic;
        this.passwordHash = passwordHash;
        this.allowSpectators = allowSpectators;
        this.useAiOpponent = useAiOpponent;
        this.aiDifficulty = aiDifficulty;
    }

    public static LobbySettings publicLobby() {
        return new LobbySettings(true, null, false, false, null);
    }

    public static LobbySettings privateLobby(String password) {
        return new LobbySettings(false, hashPassword(password), false, false, null);
    }

    public static LobbySettings withAiOpponent(AiDifficulty difficulty) {
        return new LobbySettings(false, null, false, true, difficulty);
    }

    public static LobbySettings custom(boolean isPublic, String password, boolean allowSpectators,
                                       boolean useAiOpponent, AiDifficulty aiDifficulty) {
        String passwordHash = password != null ? hashPassword(password) : null;
        return new LobbySettings(isPublic, passwordHash, allowSpectators, useAiOpponent, aiDifficulty);
    }

    public static LobbySettings reconstruct(boolean isPublic, String passwordHash, boolean allowSpectators,
                                            boolean useAiOpponent, AiDifficulty aiDifficulty) {
        return new LobbySettings(isPublic, passwordHash, allowSpectators, useAiOpponent, aiDifficulty);
    }

    public boolean requiresPassword() {
        return !isPublic && passwordHash != null;
    }

    public boolean verifyPassword(String password) {
        if (passwordHash == null) {
            return true;
        }
        return passwordHash.equals(hashPassword(password));
    }

    private static String hashPassword(String password) {
        // simple hash for now could use bcrypt or smth later
        return String.valueOf(password.hashCode());
    }
}