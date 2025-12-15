package com.banditgames.platform.players.adapter.in.request;

import com.banditgames.platform.players.adapter.in.dto.FirstLoginDto;
import com.banditgames.platform.players.adapter.in.dto.PlayerSettingsDto;
import com.banditgames.platform.players.domain.PlayerSettings;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePlayerRequest(

        String displayName,
        String avatarUrl,
        String bio,
        FirstLoginDto notificationSettings

) {}