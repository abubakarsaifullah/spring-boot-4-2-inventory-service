CREATE TABLE IF NOT EXISTS stock_item (
    sku       VARCHAR(32) NOT NULL,
    warehouse VARCHAR(16) NOT NULL,
    quantity  INTEGER     NOT NULL CHECK (quantity >= 0),
    source    VARCHAR(64) NOT NULL,
    PRIMARY KEY (sku, warehouse)
);
