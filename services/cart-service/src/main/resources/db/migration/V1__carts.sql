CREATE TABLE carts (
    owner_id VARCHAR(64) NOT NULL,
    seller_id VARCHAR(64) NOT NULL,
    CONSTRAINT carts_pkey PRIMARY KEY (owner_id)
);

CREATE TABLE cart_items (
    owner_id VARCHAR(64) NOT NULL,
    sku VARCHAR(64) NOT NULL,
    quantity INTEGER NOT NULL,
    unit_amount NUMERIC(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    CONSTRAINT cart_items_pkey PRIMARY KEY (owner_id, sku),
    CONSTRAINT cart_items_cart_fk FOREIGN KEY (owner_id) REFERENCES carts (owner_id)
);
