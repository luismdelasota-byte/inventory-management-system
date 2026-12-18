ALTER TABLE stock_movements
    DROP CONSTRAINT fk_stock_movements_user;

ALTER TABLE stock_movements
    ALTER COLUMN user_id DROP NOT NULL;

ALTER TABLE stock_movements
    ADD CONSTRAINT fk_stock_movements_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE SET NULL;
