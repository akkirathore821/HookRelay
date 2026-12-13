package com.hookrelay.event_service.controller;

import com.hookrelay.event_service.dto.*;
import com.hookrelay.event_service.enums.EventStatus;
import com.hookrelay.event_service.service.EventService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }


    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest request, @RequestHeader("Idempotency-Key") String idempotencyKey) {

        EventResponse response = eventService.createEvent(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/{eventId}")
    public ResponseEntity<EventDetailsResponse> getEvent(@PathVariable UUID eventId, @RequestParam UUID tenantId) {

        EventDetailsResponse response = eventService.getEvent(eventId, tenantId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/test/load")
    public ResponseEntity<String> getTeatLoad() {
        return ResponseEntity.ok("Load balancer");
    }


    @GetMapping
    public ResponseEntity<Page<EventSummaryResponse>> getEvents(
            @RequestParam UUID tenantId,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(required = false) String eventType,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        System.out.println("===============================================");

        Page<EventSummaryResponse> response = eventService.getEvents(tenantId, status, eventType, pageable);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{eventId}/status")
    public ResponseEntity<EventDetailsResponse> updateEventStatus(@PathVariable UUID eventId, @RequestParam UUID tenantId,
                                                                  @RequestBody UpdateEventStatusRequest request) {

        EventDetailsResponse response = eventService.updateEventStatus(eventId, tenantId, request.status());

        return ResponseEntity.ok(response);
    }


}
