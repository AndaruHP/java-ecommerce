CREATE TABLE idempotency_keys (
    idempotency_key VARCHAR(64) NOT NULL,
    order_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT idempotency_keys_pkey PRIMARY KEY (idempotency_key),
    CONSTRAINT idempotency_keys_order_fk FOREIGN KEY (order_id) REFERENCES orders (id)
);
