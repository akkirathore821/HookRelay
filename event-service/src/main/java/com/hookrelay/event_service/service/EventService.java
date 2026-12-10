package com.hookrelay.event_service.service;

import com.hookrelay.event_service.dto.EventRequest;
import com.hookrelay.event_service.dto.EventResponse;
import com.hookrelay.event_service.entity.Event;
import com.hookrelay.event_service.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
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

        System.out.println(request.toString());

        try {
            event.setPayload(objectMapper.readTree(request.payload().toString()));
        } catch (JacksonException e) {
            throw new RuntimeException("Failed to parse event payload", e);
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
