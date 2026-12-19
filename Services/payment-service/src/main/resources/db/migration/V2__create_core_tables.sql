-- payment_intents -> what actually merchant wants to collect
CREATE TABLE payment.payment_intents (
    id                  uuid PRIMARY KEY,               -- UUIDv7, will generate in java code
    merchant_id         uuid        NOT NULL,           -- no foriegn key uses here
    livemode            boolean     NOT NULL,           -- from the API key -> sk_test_ vs sk_live_
    amount              bigint      NOT NULL,
    currency            char(3)     NOT NULL,           -- 'INR', 'JPY' etc.
    status              text        NOT NULL CHECK (status IN (
                            'requires_payment_method','requires_confirmation','requires_action',
                            'processing','requires_capture','succeeded','canceled','failed')),
    capture_method      text        NOT NULL DEFAULT 'automatic'
                            CHECK (capture_method IN ('automatic','manual')),
    client_secret       text        NOT NULL UNIQUE,
    description         text,
    metadata            jsonb       NOT NULL DEFAULT '{}'::jsonb,
    cancellation_reason text,
    canceled_at         timestamptz,
    version             bigint      NOT NULL DEFAULT 0,
    created_at          timestamptz NOT NULL DEFAULT now(),
    updated_at          timestamptz NOT NULL DEFAULT now()
);
-- index on marchant id if tie -> latest intent if tie -> intent id desc
CREATE INDEX ix_intents_merchant_created
    ON payment.payment_intents (merchant_id, created_at DESC, id DESC);

-- one 1 intent -> attempts at the bank
CREATE TABLE payment.payment_attempts (
    id                   uuid PRIMARY KEY,
    payment_intent_id    uuid        NOT NULL,
    merchant_id          uuid        NOT NULL,
    attempt_number       int         NOT NULL,
    payment_method_type  text        NOT NULL CHECK (payment_method_type IN ('card','upi')), --lets include only 2 for now cards, upi
    payment_method_token text        NOT NULL,          -- tok_..., never a PAN
    card_brand           text,
    card_last4           char(4),
    amount               bigint      NOT NULL CHECK (amount > 0),
    currency             char(3)     NOT NULL,
    status               text        NOT NULL CHECK (status IN (
                             'created','processing','authorized','failed','canceled')),
    acquirer             text        NOT NULL DEFAULT 'acquirer_sim',
    acquirer_reference   text,                          -- filled in once the bank answers
    decline_reason       text,                          -- our DeclineReason, not the bank's code
    processing_started_at timestamptz,
    completed_at         timestamptz,
    version              bigint      NOT NULL DEFAULT 0,
    created_at           timestamptz NOT NULL DEFAULT now(),
    updated_at           timestamptz NOT NULL DEFAULT now(),
    UNIQUE (payment_intent_id, attempt_number)
);
CREATE UNIQUE INDEX ux_attempts_acquirer_ref
    ON payment.payment_attempts (acquirer, acquirer_reference) WHERE acquirer_reference IS NOT NULL;
-- for sweeper -> to find attemp stuck on processing
CREATE INDEX ix_attempts_processing
    ON payment.payment_attempts (processing_started_at) WHERE status = 'processing';

-- append only history of every status change
CREATE TABLE payment.payment_events (
    id                 uuid PRIMARY KEY,
    payment_intent_id  uuid        NOT NULL REFERENCES payment.payment_intents(id),
    merchant_id        uuid        NOT NULL,
    payment_attempt_id uuid        REFERENCES payment.payment_attempts(id),
    sequence_no        int         NOT NULL,
    event_type         text        NOT NULL,
    from_status        text,
    to_status          text        NOT NULL,
    payload            jsonb       NOT NULL DEFAULT '{}'::jsonb,
    occurred_at        timestamptz NOT NULL,
    created_at         timestamptz NOT NULL DEFAULT now(),
    UNIQUE (payment_intent_id, sequence_no)
);

-- idempotency keys
CREATE TABLE payment.idempotency_keys (
    merchant_id         uuid        NOT NULL,
    idempotency_key     text        NOT NULL CHECK (length(idempotency_key) <= 255),
    request_method      text        NOT NULL,
    request_path        text        NOT NULL,
    request_fingerprint char(64)    NOT NULL,
    status              text        NOT NULL CHECK (status IN ('in_progress','completed')),
    response_status     int,
    response_body       jsonb,
    resource_id         uuid,
    locked_at           timestamptz,
    expires_at          timestamptz NOT NULL,           -- created_at + 24 h
    created_at          timestamptz NOT NULL DEFAULT now(),
    updated_at          timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (merchant_id, idempotency_key)
);
CREATE INDEX ix_idem_expires ON payment.idempotency_keys (expires_at);
