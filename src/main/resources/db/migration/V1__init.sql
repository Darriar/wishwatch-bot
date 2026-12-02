CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    chat_id BIGINT NOT NULL UNIQUE,
    username VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE wishlist_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    url TEXT NOT NULL CHECK (url ~ '^https://.+'),
    title VARCHAR(500),
    current_price NUMERIC(20, 8) CHECK (current_price > 0),
    target_price NUMERIC(20, 8) CHECK (target_price > 0),
    currency VARCHAR(3) CHECK (currency ~ '^[A-Z]{3}$'),
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'TARGET_REACHED', 'PARSE_ERROR', 'ARCHIVED')),
    last_checked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_wishlist_items_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_last_checked_after_created
        CHECK (last_checked_at IS NULL OR last_checked_at >= created_at)
);

CREATE TABLE price_history (
    id BIGSERIAL PRIMARY KEY,
    item_id BIGINT NOT NULL REFERENCES wishlist_items(id) ON DELETE CASCADE,
    price NUMERIC(20, 8) NOT NULL CHECK (price > 0),
    checked_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_price_history_item
        FOREIGN KEY (item_id) REFERENCES wishlist_items(id) ON DELETE CASCADE
);

CREATE INDEX idx_wishlist_items_user_id ON wishlist_items(user_id);
CREATE INDEX idx_price_history_item_checked ON price_history(item_id, checked_at DESC);