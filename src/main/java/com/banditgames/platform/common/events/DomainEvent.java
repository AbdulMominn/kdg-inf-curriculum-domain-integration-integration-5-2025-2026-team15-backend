package com.banditgames.platform.common.events;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {
    Instant eventPit();
    UUID uuid();
    EventCatalog eventCatalog();
}
