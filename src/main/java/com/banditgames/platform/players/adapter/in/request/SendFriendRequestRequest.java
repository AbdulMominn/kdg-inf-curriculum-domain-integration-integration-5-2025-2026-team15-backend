package com.banditgames.platform.players.adapter.in.request;

import jakarta.validation.constraints.NotBlank;

public record SendFriendRequestRequest(
    @NotBlank(message = "Recipient ID is required")
    String recipientId
) {
}
