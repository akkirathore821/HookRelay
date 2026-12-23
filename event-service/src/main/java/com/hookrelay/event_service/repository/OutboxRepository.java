package com.hookrelay.event_service.repository;

import com.hookrelay.event_service.entity.OutboxEvent;
import com.hookrelay.event_service.enums.OutboxEventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OutboxRepository
        extends JpaRepository<OutboxEvent, UUID> {

    List<OutboxEvent> findTop100ByStatusOrderByCreatedAtAsc(OutboxEventStatus status);

    @Query(value = """
    SELECT *
    FROM outbox_events
    WHERE
        (
            status = 'PENDING'
            AND (
                next_attempt_at IS NULL
                OR next_attempt_at <= CURRENT_TIMESTAMP
            )
        )
        OR
        (
            status = 'PROCESSING'
            AND (
                claimed_at IS NULL
                OR claimed_at < CURRENT_TIMESTAMP - INTERVAL '5 minutes'
            )
        )
    ORDER BY created_at ASC
    LIMIT 100
    FOR UPDATE SKIP LOCKED
    """, nativeQuery = true)
    List<OutboxEvent> findPendingEventsForUpdate();
}