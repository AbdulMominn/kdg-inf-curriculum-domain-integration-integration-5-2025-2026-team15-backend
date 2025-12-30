package com.banditgames.platform.players.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AchievementAcquiredMessage(
    @JsonProperty("game_id")
    UUID gameId,
    @JsonProperty("player_id")
    UUID playerId,
    @JsonProperty("player_name")
    String playerName,
    @JsonProperty("achievement_type")
    String achievementType,
    @JsonProperty("achievement_description")
    String achievementDescription,
    @JsonProperty("message_type")
    String messageType,
    @JsonProperty("timestamp")
    Instant timestamp
) {}