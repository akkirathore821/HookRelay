package com.hookrelay.event_service.service;

import com.hookrelay.event_service.dto.EventDetailsResponse;
import com.hookrelay.event_service.dto.EventRequest;
import com.hookrelay.event_service.dto.EventResponse;
import com.hookrelay.event_service.dto.EventSummaryResponse;
import com.hookrelay.event_service.entity.Event;
import com.hookrelay.event_service.exception.ResourceNotFoundException;
import com.hookrelay.event_service.repository.EventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;


@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ObjectMapper objectMapper;

    public EventService(EventRepository eventRepository, ObjectMapper objectMapper) {
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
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
                    event.getStatus(),
                    event.getCreatedAt()
            );
        }

        Event event = new Event();

        event.setTenantId(request.tenantId());
        event.setEventType(request.eventType());
        event.setIdempotencyKey(idempotencyKey);

        event.setPayload(objectMapper.valueToTree(request.payload()));

        Event savedEvent = eventRepository.save(event);

        return new EventResponse(
                savedEvent.getId(),
                savedEvent.getEventType(),
                savedEvent.getStatus(),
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
                    event.getStatus(),
                    event.getCreatedAt()
            );
    }


    @Transactional(readOnly = true)
    public Page<EventSummaryResponse> getEvents(UUID tenantId, String status, String eventType, Pageable pageable) {

        return eventRepository.searchEvents(tenantId, status, eventType, pageable)
                .map(event -> new EventSummaryResponse(
                event.getId(),
                event.getEventType(),
                event.getStatus(),
                event.getCreatedAt()
        ));
    }
}
