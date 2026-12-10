
CREATE TABLE events (
                        id UUID PRIMARY KEY,
                        tenant_id UUID NOT NULL,
                        event_type VARCHAR(150) NOT NULL,
                        payload JSONB NOT NULL,
                        status VARCHAR(30) NOT NULL,
                        created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_events_tenant_id
    ON events(tenant_id);

CREATE INDEX idx_events_created_at
    ON events(created_at);
