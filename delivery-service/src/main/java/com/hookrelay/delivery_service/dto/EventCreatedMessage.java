package com.hookrelay.delivery_service.dto;
//
//import java.time.Instant;
//import java.util.UUID;
//
//public record EventCreatedMessage(
//        UUID eventId,
//        UUID tenantId,
//        String eventType,

import java.time.Instant;
import java.util.UUID;

////        String payload,
//        Instant createdAt
//) {}

public class EventCreatedMessage {

    private UUID eventId;
    private UUID tenantId;
    private String eventType;
    //        String payload;
    private Instant createdAt;

    public EventCreatedMessage(UUID eventId, UUID tenantId, String eventType, Instant createdAt) {
        this.eventId = eventId;
        this.tenantId = tenantId;
        this.eventType = eventType;
        this.createdAt = createdAt;
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public void setTenantId(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
