package com.banditgames.platform.players.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AchievementAcquiredMessage(
    @JsonProperty("game_id") @JsonAlias("gameId")
    UUID gameId,

    @JsonProperty("player_id") @JsonAlias("playerId")
    UUID playerId,

    @JsonProperty("player_name") @JsonAlias("playerName")
    String playerName,

    @JsonProperty("achievementType") @JsonAlias("achievement_type")
    String achievementType,

    @JsonProperty("achievementDescription") @JsonAlias("achievement_description")
    String achievementDescription,

    @JsonProperty("message_type") @JsonAlias("messageType")
    String messageType,

    @JsonProperty("timestamp") @JsonAlias("time") @JsonDeserialize(using = FlexibleInstantDeserializer.class)
    Instant timestamp
) {}