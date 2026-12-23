CREATE TABLE deliveries (

                            id UUID PRIMARY KEY,

                            tenant_id UUID NOT NULL,

                            event_id UUID NOT NULL,

                            subscription_id UUID NOT NULL,

                            event_type VARCHAR(150) NOT NULL,

                            target_url TEXT NOT NULL,

                            payload JSONB NOT NULL,

                            status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                            attempts INTEGER NOT NULL DEFAULT 0,

                            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                            next_attempt_at TIMESTAMPTZ,

                            claimed_at TIMESTAMPTZ,

                            delivered_at TIMESTAMPTZ,

                            last_error TEXT,

                            CONSTRAINT uk_event_subscription
                                UNIQUE (event_id, subscription_id)
);

CREATE INDEX idx_deliveries_status_next_attempt
    ON deliveries(status, next_attempt_at);

CREATE INDEX idx_deliveries_tenant_created
    ON deliveries(tenant_id, created_at DESC);

CREATE INDEX idx_deliveries_event
    ON deliveries(event_id);