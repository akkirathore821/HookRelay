
ALTER TABLE events
    ADD COLUMN idempotency_key VARCHAR(255);

ALTER TABLE events
    ADD CONSTRAINT uk_events_tenant_idempotency
        UNIQUE (tenant_id, idempotency_key);
