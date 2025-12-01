package com.banditgames.platform.lobby.domain;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class LobbyParticipant {
    private final UUID id;
    private final UUID playerId;
    private final String displayName;
    private final String teamAssignment;
    private final Instant joinedAt;
    private final boolean isHost;
    private boolean ready;
    private GameResult result;

    private LobbyParticipant(UUID playerId, String displayName, String teamAssignment, boolean isHost) {
        this.id = UUID.randomUUID();
        this.playerId = playerId;
        this.displayName = displayName;
        this.teamAssignment = teamAssignment;
        this.joinedAt = Instant.now();
        this.isHost = isHost;
        this.ready = isHost;
        this.result = null;
    }

    public LobbyParticipant(UUID id, UUID playerId, String displayName, String teamAssignment,
                           Instant joinedAt, boolean isHost, boolean ready, GameResult result) {
        this.id = id;
        this.playerId = playerId;
        this.displayName = displayName;
        this.teamAssignment = teamAssignment;
        this.joinedAt = joinedAt;
        this.isHost = isHost;
        this.ready = ready;
        this.result = result;
    }

    public static LobbyParticipant createHost(UUID playerId) {
        return new LobbyParticipant(playerId, null, "WHITE", true);
    }

    public static LobbyParticipant create(UUID playerId, String displayName, String teamAssignment) {
        return new LobbyParticipant(playerId, displayName, teamAssignment, false);
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public void setResult(GameResult result) {
        this.result = result;
    }
}