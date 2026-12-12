package com.hookrelay.event_service.dto;

import tools.jackson.databind.JsonNode;


import java.time.Instant;
import java.util.UUID;

public record EventDetailsResponse(
        UUID eventId,
        String eventType,
        JsonNode payload,
        String status,
        Instant createdAt
) {
}
