CREATE TABLE purchases (
    order_id UUID NOT NULL,
    sku VARCHAR(64) NOT NULL,
    buyer_id VARCHAR(64) NOT NULL,
    CONSTRAINT purchases_pkey PRIMARY KEY (order_id)
);
