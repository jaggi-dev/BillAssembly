CREATE SEQUENCE merchant.merchant_code_seq;

CREATE TABLE merchant.merchants (
    id               uuid PRIMARY KEY,                       -- UUIDv7 from Java
    merchant_code    text        NOT NULL UNIQUE
        DEFAULT 'MER' || lpad(nextval('merchant.merchant_code_seq')::text, 6, '0'),
    legal_name       text        NOT NULL,
    display_name     text        NOT NULL,
    business_type    text        NOT NULL,
    mcc              char(4)     NOT NULL,
    pan              char(10)    NOT NULL,
    gstin            char(15)    UNIQUE,
    state_code       char(2),
    email            text        NOT NULL,
    phone            text,
    website          text,
    address_line1    text        NOT NULL,
    address_line2    text,
    city             text        NOT NULL,
    state            text        NOT NULL,
    postal_code      text        NOT NULL,
    country          char(2)     NOT NULL,
    default_currency char(3)     NOT NULL,
    status           text        NOT NULL,
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now()
);

