package com.hookrelay.event_service.dto;

import java.time.Instant;
import java.util.UUID;

public record EventSummaryResponse(
        UUID eventId,
        String eventType,
        String status,
        Instant createdAt
) {}