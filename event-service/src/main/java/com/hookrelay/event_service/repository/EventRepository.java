package com.hookrelay.event_service.repository;

import com.hookrelay.event_service.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository
        extends JpaRepository<Event, UUID> {

    List<Event> findByTenantId(UUID tenantId);

    List<Event> findByTenantIdAndStatus(UUID tenantId, String status);

    Optional<Event> findByTenantIdAndIdempotencyKey(UUID tenantId, String idempotencyKey);

    Optional<Event> findByIdAndTenantId(UUID id, UUID tenantId);

}