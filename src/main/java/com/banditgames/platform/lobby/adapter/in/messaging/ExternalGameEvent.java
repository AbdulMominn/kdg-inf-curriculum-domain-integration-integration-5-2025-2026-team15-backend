package com.banditgames.platform.lobby.adapter.in.messaging;

import java.time.Instant;

public interface ExternalGameEvent {
    String getMessageType();
    Instant getTimestamp();
}