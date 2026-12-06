CREATE TABLE inbox (
    event_id UUID NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT inbox_pkey PRIMARY KEY (event_id)
);
