ALTER TABLE order_info
    ADD COLUMN payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    ADD COLUMN payment_method VARCHAR(40),
    ADD COLUMN payment_transaction_id VARCHAR(80);
