CREATE TABLE vouchers (
    code VARCHAR(32) NOT NULL,
    percent_off INTEGER NOT NULL,
    remaining INTEGER NOT NULL,
    CONSTRAINT vouchers_pkey PRIMARY KEY (code)
);

CREATE TABLE voucher_reservations (
    order_id UUID NOT NULL,
    code VARCHAR(32) NOT NULL,
    percent_off INTEGER NOT NULL,
    CONSTRAINT voucher_reservations_pkey PRIMARY KEY (order_id),
    CONSTRAINT voucher_reservations_code_fkey FOREIGN KEY (code) REFERENCES vouchers (code)
);

INSERT INTO vouchers (code, percent_off, remaining) VALUES ('SAVE10', 10, 100);
