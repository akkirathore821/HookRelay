ALTER TABLE outbox_events
    ADD COLUMN claimed_at TIMESTAMPTZ,
ADD COLUMN next_attempt_at TIMESTAMPTZ;