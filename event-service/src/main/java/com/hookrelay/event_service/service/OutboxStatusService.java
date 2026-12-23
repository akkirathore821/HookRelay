package com.hookrelay.event_service.service;

import com.hookrelay.event_service.entity.OutboxEvent;
import com.hookrelay.event_service.enums.OutboxEventStatus;
import com.hookrelay.event_service.repository.OutboxRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class OutboxStatusService {

    private final OutboxRepository outboxRepository;

    public OutboxStatusService(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void markPublished(UUID id) {

        OutboxEvent event = outboxRepository.findById(id)
                .orElseThrow();

        event.setStatus(OutboxEventStatus.PUBLISHED);
        event.setPublishedAt(Instant.now());
        event.setLastError(null);
        event.setClaimedAt(null);
        event.setNextAttemptAt(null);
    }

    @Transactional
    public void markFailed(UUID id, String error) {

        OutboxEvent event = outboxRepository.findById(id)
                .orElseThrow();

        int attempts = event.getAttempts() + 1;

        event.setAttempts(attempts);
        event.setLastError(error);
        event.setClaimedAt(null);

        if (attempts >= 8) {

            event.setStatus(OutboxEventStatus.FAILED);
            event.setNextAttemptAt(null);

            return;
        }

        long delaySeconds = Math.min(
                300,
                1L << Math.min(attempts, 8)
        );

        event.setStatus(OutboxEventStatus.PENDING);

        event.setNextAttemptAt(
                Instant.now().plusSeconds(delaySeconds)
        );
    }

    @Transactional
    public void replayFailedEvent(UUID id) {

        OutboxEvent event = outboxRepository.findById(id)
                .orElseThrow();

        if (event.getStatus() != OutboxEventStatus.FAILED) {
            throw new IllegalStateException(
                    "Only FAILED outbox events can be replayed"
            );
        }

        event.setStatus(OutboxEventStatus.PENDING);
        event.setAttempts(0);
        event.setLastError(null);
        event.setClaimedAt(null);
        event.setNextAttemptAt(null);
        event.setPublishedAt(null);
    }
}