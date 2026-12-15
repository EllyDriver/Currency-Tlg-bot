CREATE TABLE IF NOT EXISTS subscribers (
    uuid        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tlg_id      BIGINT NOT NULL UNIQUE,
    price       NUMERIC DEFAULT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );