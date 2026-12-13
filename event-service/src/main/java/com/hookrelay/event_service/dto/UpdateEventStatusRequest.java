package com.hookrelay.event_service.dto;

import com.hookrelay.event_service.enums.EventStatus;

public record UpdateEventStatusRequest(
        EventStatus status
) {}