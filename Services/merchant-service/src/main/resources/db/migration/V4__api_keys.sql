CREATE TABLE merchant.api_keys (
    id          uuid        PRIMARY KEY,
    merchant_id uuid        NOT NULL REFERENCES merchant.merchants (id),
    type        text        NOT NULL CHECK (type IN ('secret', 'publishable')),
    mode        text        NOT NULL CHECK (mode IN ('test', 'live')),
    prefix      text        NOT NULL,
    key_hash    char(64)    NOT NULL UNIQUE,
    last4       char(4)     NOT NULL,
    name        text        NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT now(),
    revoked_at  timestamptz
);

CREATE INDEX ix_api_keys_merchant_active
    ON merchant.api_keys (merchant_id) WHERE revoked_at IS NULL;
