package com.banditgames.platform.lobby.domain;

import com.banditgames.platform.players.domain.PlayerId;
import lombok.Getter;

import java.time.Instant;

@Getter
public class LobbyParticipant {
    private final PlayerId playerId;
    private final String displayName;
    private final Instant joinedAt;
    private final String teamAssignment; // e.g., "WHITE", "BLACK" for chess
    private boolean isReady;
    
    public LobbyParticipant(PlayerId playerId, String displayName, String teamAssignment) {
        this.playerId = playerId;
        this.displayName = displayName;
        this.teamAssignment = teamAssignment;
        this.joinedAt = Instant.now();
        this.isReady = false;
    }
    
    public void setReady(boolean ready) {
        this.isReady = ready;
    }
    
    public void toggleReady() {
        this.isReady = !this.isReady;
    }
}
