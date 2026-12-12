
package com.hookrelay.event_service.controller;

import com.hookrelay.event_service.dto.EventRequest;
import com.hookrelay.event_service.dto.EventResponse;
import com.hookrelay.event_service.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }


    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody EventRequest request, @RequestHeader("Idempotency-Key") String idempotencyKey) {

        System.out.println(idempotencyKey + "===1===");

        EventResponse response =
                eventService.createEvent(request, idempotencyKey);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

}
