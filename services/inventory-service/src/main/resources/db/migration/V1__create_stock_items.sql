CREATE TABLE stock_items (
    sku VARCHAR(64) NOT NULL,
    available INTEGER NOT NULL,
    CONSTRAINT stock_items_pkey PRIMARY KEY (sku)
);
