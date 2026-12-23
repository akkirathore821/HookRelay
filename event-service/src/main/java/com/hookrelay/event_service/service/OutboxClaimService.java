package com.hookrelay.event_service.service;

import com.hookrelay.event_service.entity.OutboxEvent;
import com.hookrelay.event_service.enums.OutboxEventStatus;
import com.hookrelay.event_service.repository.OutboxRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class OutboxClaimService {

    private final OutboxRepository outboxRepository;

    public OutboxClaimService(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public List<OutboxEvent> claimPendingEvents() {

        List<OutboxEvent> events =
                outboxRepository.findPendingEventsForUpdate();

        Instant now = Instant.now();

        for (OutboxEvent event : events) {
            event.setStatus(OutboxEventStatus.PROCESSING);
            event.setClaimedAt(now);
            event.setNextAttemptAt(null);
        }

        return events;
    }
}