package com.hookrelay.event_service.dto;

import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

public record EventCreatedMessage(
        UUID eventId,
        UUID tenantId,
        String eventType,
//        String payload,
        Instant createdAt
) {}