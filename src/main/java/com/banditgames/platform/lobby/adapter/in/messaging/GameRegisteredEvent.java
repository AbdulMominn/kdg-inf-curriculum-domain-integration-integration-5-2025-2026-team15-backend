package com.banditgames.platform.lobby.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GameRegisteredEvent(
    UUID registrationId,
    String frontendUrl,
    String pictureUrl,
    List<AvailableAchievement> availableAchievements,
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
    
    public record AvailableAchievement(String code, String description) {}
}