package com.hookrelay.event_service.dto;

import java.time.Instant;
import java.util.UUID;

public record EventResponse(
        UUID eventId,
        String eventType,
        String status,
        Instant createdAt
) {
}
