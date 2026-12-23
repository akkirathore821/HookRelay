package com.hookrelay.event_service.repository;

import com.hookrelay.event_service.entity.Event;
import com.hookrelay.event_service.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepository
        extends JpaRepository<Event, UUID> {

    List<Event> findByTenantId(UUID tenantId);

//    List<Event> findByTenantIdAndStatus(UUID tenantId, String status);

    Optional<Event> findByTenantIdAndIdempotencyKey(UUID tenantId, String idempotencyKey);

    Optional<Event> findByIdAndTenantId(UUID id, UUID tenantId);

    @Query("""
    SELECT e FROM Event e
    WHERE e.tenantId = :tenantId
    AND (:status IS NULL OR e.status = :status)
    AND (:eventType IS NULL OR e.eventType = :eventType)
    """)
    Page<Event> searchEvents(@Param("tenantId") UUID tenantId, @Param("status") EventStatus status,
                             @Param("eventType") String eventType, Pageable pageable);

}