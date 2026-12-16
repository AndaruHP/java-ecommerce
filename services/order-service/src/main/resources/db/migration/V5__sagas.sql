CREATE TABLE sagas (
    order_id UUID NOT NULL,
    status VARCHAR(32) NOT NULL,
    last_step VARCHAR(32) NOT NULL,
    version BIGINT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    deadline_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT sagas_pkey PRIMARY KEY (order_id),
    CONSTRAINT sagas_order_fk FOREIGN KEY (order_id) REFERENCES orders (id)
);

CREATE INDEX sagas_expired_idx ON sagas (deadline_at) WHERE status = 'RUNNING';
