ALTER TABLE orders
    ADD COLUMN confirmed_by_user_id BIGINT DEFAULT NULL,
    ADD COLUMN confirmed_by_name VARCHAR(150) DEFAULT NULL,
    ADD COLUMN confirmed_at DATETIME DEFAULT NULL,
    ADD CONSTRAINT fk_orders_confirmed_by FOREIGN KEY (confirmed_by_user_id)
        REFERENCES users (user_id) ON DELETE SET NULL;

ALTER TABLE purchase_receipts
    ADD COLUMN created_by_name VARCHAR(150) DEFAULT NULL,
    ADD COLUMN completed_by_user_id BIGINT DEFAULT NULL,
    ADD COLUMN completed_by_name VARCHAR(150) DEFAULT NULL,
    ADD COLUMN completed_at DATETIME DEFAULT NULL,
    ADD CONSTRAINT fk_receipts_completed_by FOREIGN KEY (completed_by_user_id)
        REFERENCES users (user_id) ON DELETE SET NULL;
