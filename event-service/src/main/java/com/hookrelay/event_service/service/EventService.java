package com.hookrelay.event_service.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.hookrelay.event_service.dto.EventRequest;
import com.hookrelay.event_service.dto.EventResponse;
import com.hookrelay.event_service.entity.Event;
import com.hookrelay.event_service.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;


@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ObjectMapper objectMapper;

    public EventService(EventRepository eventRepository, ObjectMapper objectMapper) {
        this.eventRepository = eventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public EventResponse createEvent(EventRequest request) {

        Event event = new Event();

        event.setTenantId(request.tenantId());
        event.setEventType(request.eventType());

        try {
            event.setPayload(
                    objectMapper.writeValueAsString(request.payload())
            );
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException(
                    "Invalid event payload", exception
            );
        }

        Event savedEvent = eventRepository.save(event);

        return new EventResponse(
                savedEvent.getId(),
                savedEvent.getEventType(),
                savedEvent.getStatus(),
                savedEvent.getCreatedAt()
        );
    }
}
