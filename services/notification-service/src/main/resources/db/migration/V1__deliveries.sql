CREATE TABLE deliveries (
    order_id UUID NOT NULL,
    recipient VARCHAR(200) NOT NULL,
    sku VARCHAR(64) NOT NULL,
    quantity INTEGER NOT NULL,
    sent_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT deliveries_pkey PRIMARY KEY (order_id)
);
