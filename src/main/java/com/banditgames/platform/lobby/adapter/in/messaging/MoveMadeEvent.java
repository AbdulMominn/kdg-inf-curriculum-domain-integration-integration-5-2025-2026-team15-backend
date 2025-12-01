package com.banditgames.platform.lobby.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.UUID;

public record MoveMadeEvent(
    UUID gameId,
    String fromPosition,
    String toPosition,
    String notation,
    String stateAfterMove,
    String player,
    int moveNumber,
    String player1Name,
    String player2Name,
    Instant moveTime,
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