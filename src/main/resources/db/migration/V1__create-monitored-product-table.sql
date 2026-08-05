CREATE TABLE monitored_product (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    url TEXT NOT NULL,
    css_selector TEXT NOT NULL,
    current_price NUMERIC(19, 2),
    last_update TIMESTAMP
);