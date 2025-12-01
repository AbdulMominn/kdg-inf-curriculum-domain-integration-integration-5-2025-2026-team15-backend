package com.banditgames.platform.lobby.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

public record GameEndedEvent(
    UUID gameId,
    String player1Name,
    String player2Name,
    String finalState,
    String endReason,
    String winner,
    int totalMoves,
    String messageType,
    Instant timestamp
) implements ExternalGameEvent {
    
    @Override
    public String getMessageType() {
        return messageType;
    }
    
    @Override
    public Instant getTimestamp() {
        return timestamp;
    }
}