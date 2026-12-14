CREATE TABLE price_history (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES monitored_product(id) ON DELETE CASCADE,
    price NUMERIC(19, 2) NOT NULL,
    checked_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_price_history_product_checked
    ON price_history (product_id, checked_at DESC);
