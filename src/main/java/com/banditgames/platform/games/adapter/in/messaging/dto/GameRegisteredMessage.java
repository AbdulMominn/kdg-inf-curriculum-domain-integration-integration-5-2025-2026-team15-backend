package com.banditgames.platform.games.adapter.in.messaging.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.banditgames.platform.common.adapter.InstantDeserializer;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record GameRegisteredMessage(
    @JsonProperty("registrationId")
    UUID registrationId,
    
    @JsonProperty("frontendUrl")
    String frontendUrl,
    
    @JsonProperty("pictureUrl")
    String pictureUrl,
    
    @JsonProperty("availableAchievements")
    List<AchievementInfo> availableAchievements,
    
    @JsonProperty("messageType")
    String messageType,
    
    @JsonProperty("timestamp")
    @JsonDeserialize(using = InstantDeserializer.class)
    Instant timestamp
) {
    public record AchievementInfo(
        @JsonProperty("code")
        String code,
        
        @JsonProperty("description")
        String description
    ) {}
}
