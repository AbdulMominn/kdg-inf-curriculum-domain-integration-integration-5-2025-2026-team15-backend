package com.banditgames.platform.lobby.adapter.in.request;

import jakarta.validation.constraints.NotNull;

public record SetReadyRequest(
    @NotNull(message = "Ready status is required")
    boolean ready
) {}