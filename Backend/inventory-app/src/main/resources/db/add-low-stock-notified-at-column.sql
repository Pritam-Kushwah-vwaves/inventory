-- Run once on existing databases if INVENTORY was created before LOW_STOCK_NOTIFIED_AT existed.
ALTER TABLE INVENTORY
    ADD COLUMN LOW_STOCK_NOTIFIED_AT DATETIME(6) NULL
    COMMENT 'Last time a low-stock email was sent; cleared when stock rises above reorder point';
