package com.hookrelay.delivery_service.repository;

import com.hookrelay.delivery_service.entity.Delivery;
import com.hookrelay.delivery_service.enums.DeliveryStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeliveryRepository
        extends JpaRepository<Delivery, UUID> {

    Optional<Delivery> findByIdAndTenantId(UUID id, UUID tenantId);

    Page<Delivery> findByTenantId(UUID tenantId, Pageable pageable);

    Page<Delivery> findByTenantIdAndStatus(UUID tenantId, DeliveryStatus status, Pageable pageable);

    Optional<Delivery> findByEventIdAndSubscriptionId(UUID eventId, UUID subscriptionId);

    boolean existsByEventIdAndSubscriptionId(UUID eventId, UUID subscriptionId);
}