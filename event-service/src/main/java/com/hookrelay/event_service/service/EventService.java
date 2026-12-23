package com.hookrelay.event_service.service;

import com.hookrelay.event_service.dto.*;
import com.hookrelay.event_service.entity.Event;
import com.hookrelay.event_service.entity.OutboxEvent;
import com.hookrelay.event_service.enums.EventStatus;
import com.hookrelay.event_service.enums.OutboxEventStatus;
import com.hookrelay.event_service.exception.ResourceNotFoundException;
import com.hookrelay.event_service.repository.EventRepository;
import com.hookrelay.event_service.repository.OutboxRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;

import static com.hookrelay.event_service.constants.constants.Constants.Create_HookRelay_Events_Topic;


@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ObjectMapper objectMapper;
//    private final EventProducer eventProducer;
    private final OutboxRepository outboxRepository;

    public EventService(EventRepository eventRepository, ObjectMapper objectMapper, OutboxRepository outboxRepository) {
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public EventResponse createEvent(EventRequest request, String idempotencyKey) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency-Key header is required");
        }

        if (idempotencyKey.length() > 255) {
            throw new IllegalArgumentException("Idempotency-Key cannot exceed 255 characters");
        }

        // Check whether this request was already processed
        Optional<Event> existingEvent = eventRepository
                .findByTenantIdAndIdempotencyKey(request.tenantId(), idempotencyKey);

        if (existingEvent.isPresent()) {
            Event event = existingEvent.get();

            return new EventResponse(
                    event.getId(),
                    event.getEventType(),
                    event.getStatus().name(),
                    event.getCreatedAt()
            );
        }

        Event event = new Event();

        event.setTenantId(request.tenantId());
        event.setEventType(request.eventType());
        event.setIdempotencyKey(idempotencyKey);

        event.setPayload(objectMapper.valueToTree(request.payload()));

        Event savedEvent = eventRepository.save(event);

        EventCreatedMessage message = new EventCreatedMessage(
                savedEvent.getId(),
                savedEvent.getTenantId(),
                savedEvent.getEventType(),
//                objectMapper.writeValueAsString(savedEvent.getPayload()),
                savedEvent.getCreatedAt()
        );

        OutboxEvent outboxEvent = new OutboxEvent();

        outboxEvent.setEventId(savedEvent.getId());
        outboxEvent.setTopic(Create_HookRelay_Events_Topic);
        outboxEvent.setMessageKey(savedEvent.getId().toString());
        outboxEvent.setPayload(objectMapper.writeValueAsString(message));
        outboxEvent.setStatus(OutboxEventStatus.PENDING);
        outboxEvent.setAttempts(0);

        outboxRepository.save(outboxEvent);

        return new EventResponse(
                savedEvent.getId(),
                savedEvent.getEventType(),
                savedEvent.getStatus().name(),
                savedEvent.getCreatedAt()
        );
    }


    @Transactional(readOnly = true)
    public EventDetailsResponse getEvent(UUID eventId, UUID tenantId) {

        Event event = eventRepository.findByIdAndTenantId(eventId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        return new EventDetailsResponse(
                    event.getId(),
                    event.getEventType(),
                    objectMapper.valueToTree(event.getPayload()),
                    event.getStatus().name(),
                    event.getCreatedAt()
            );
    }


    @Transactional(readOnly = true)
    public Page<EventSummaryResponse> getEvents(UUID tenantId, EventStatus status, String eventType, Pageable pageable) {

        return eventRepository.searchEvents(tenantId, status, eventType, pageable)
                .map(event -> new EventSummaryResponse(
                event.getId(),
                event.getEventType(),
                event.getStatus().name(),
                event.getCreatedAt()
        ));
    }

    @Transactional
    public EventDetailsResponse updateEventStatus(UUID eventId, UUID tenantId, EventStatus nextStatus) {

        Event event = eventRepository.findByIdAndTenantId(eventId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        validateStatusTransition(event.getStatus(), nextStatus);

        event.setStatus(nextStatus);

        return new EventDetailsResponse(
                event.getId(),
                event.getEventType(),
                event.getPayload(),
                event.getStatus().name(),
                event.getCreatedAt()
        );
    }

    private JsonNode readPayload(String payload) {
        return objectMapper.readTree(payload);
    }
    private void validateStatusTransition(EventStatus current, EventStatus next) {

        boolean allowed = switch (current) {
            case PENDING, FAILED -> next == EventStatus.PROCESSING;
            case PROCESSING -> next == EventStatus.COMPLETED || next == EventStatus.FAILED;
            case COMPLETED -> false;
        };

        if (!allowed) {
            throw new IllegalArgumentException(
                    "Invalid status transition: " + current + " -> " + next
            );
        }
    }
}
