CREATE TABLE processed_event (
    event_id VARCHAR(100) PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE stock_balance (
    account_id VARCHAR(100) NOT NULL,
    sku VARCHAR(150) NOT NULL,
    available INTEGER NOT NULL,
    version BIGINT,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (account_id, sku)
);

CREATE TABLE stock_movement (
    id BIGSERIAL PRIMARY KEY,
    account_id VARCHAR(100) NOT NULL,
    sku VARCHAR(150) NOT NULL,
    event_id VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    quantity_change INTEGER NOT NULL,
    balance_after INTEGER NOT NULL,
    external_order_id VARCHAR(100),
    marketplace VARCHAR(100),
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_stock_movement_account_sku_created_at
    ON stock_movement (account_id, sku, created_at, id);

CREATE INDEX idx_stock_movement_business_key
    ON stock_movement (type, account_id, external_order_id, sku);

CREATE TABLE pending_event (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_pending_event_status ON pending_event (status);
