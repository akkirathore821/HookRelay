package com.hookrelay.event_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.UUID;

public record EventRequest(

        @NotNull(message = "Tenant ID is required")
        UUID tenantId,

        @NotBlank(message = "Event type is required")
        @Size(max = 150, message = "Event type cannot exceed 150 characters")
        String eventType,

        @NotNull(message = "Payload is required")
        Map<String, Object> payload

) {
}
