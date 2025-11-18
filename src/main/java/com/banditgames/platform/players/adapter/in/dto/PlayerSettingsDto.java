package com.banditgames.platform.players.adapter.in.dto;

import java.util.Set;
import java.util.UUID;

public record PlayerSettingsDto(
    String preferredSkillLevel,
    boolean notificationsEnabled,
    boolean friendRequestsEnabled,
    Set<UUID> favoriteGames
) {}