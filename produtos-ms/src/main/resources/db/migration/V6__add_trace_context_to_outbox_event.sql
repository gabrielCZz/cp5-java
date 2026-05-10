ALTER TABLE outbox_event
    ADD COLUMN trace_id VARCHAR(32) NULL,
    ADD COLUMN parent_span_id VARCHAR(16) NULL,
    ADD COLUMN trace_sampled BOOLEAN NULL;
