CREATE TABLE payments (
    id UUID NOT NULL,
    order_id UUID NOT NULL,
    outcome VARCHAR(16) NOT NULL,
    status VARCHAR(16) NOT NULL,
    gross_amount NUMERIC(19, 2),
    gross_currency VARCHAR(3),
    commission_amount NUMERIC(19, 2),
    commission_currency VARCHAR(3),
    payout_amount NUMERIC(19, 2),
    payout_currency VARCHAR(3),
    CONSTRAINT payments_pkey PRIMARY KEY (id)
);
