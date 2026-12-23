CREATE TABLE outbox_events (
                               id UUID PRIMARY KEY,

                               event_id UUID NOT NULL UNIQUE,

                               topic VARCHAR(255) NOT NULL,

                               message_key VARCHAR(255) NOT NULL,

                               payload TEXT NOT NULL,

                               status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

                               created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               published_at TIMESTAMPTZ,

                               attempts INTEGER NOT NULL DEFAULT 0,

                               last_error TEXT,

                               CONSTRAINT fk_outbox_event
                                   FOREIGN KEY (event_id)
                                       REFERENCES events(id)
);

CREATE INDEX idx_outbox_status_created_at
    ON outbox_events(status, created_at);