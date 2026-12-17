--liquibase formatted sql

--changeset hookline:001-tenants
CREATE TABLE tenants (
    id         UUID PRIMARY KEY,
    name       TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

--changeset hookline:001-endpoints
CREATE TABLE endpoints (
    id            UUID PRIMARY KEY,
    tenant_id     UUID NOT NULL REFERENCES tenants (id),
    url           TEXT NOT NULL,
    description   TEXT,
    secret        TEXT NOT NULL,
    status        TEXT NOT NULL CHECK (status IN ('ACTIVE', 'DISABLED')),
    failure_count INTEGER NOT NULL DEFAULT 0,
    version       BIGINT NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_endpoints_tenant_id ON endpoints (tenant_id);

--changeset hookline:001-subscriptions
CREATE TABLE subscriptions (
    id          UUID PRIMARY KEY,
    endpoint_id UUID NOT NULL REFERENCES endpoints (id),
    event_type  TEXT NOT NULL,
    UNIQUE (endpoint_id, event_type)
);

--changeset hookline:001-events
CREATE TABLE events (
    id              UUID PRIMARY KEY,
    tenant_id       UUID NOT NULL REFERENCES tenants (id),
    type            TEXT NOT NULL,
    payload         JSONB NOT NULL,
    idempotency_key TEXT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (tenant_id, idempotency_key)
);

--changeset hookline:001-deliveries
CREATE TABLE deliveries (
    id              UUID PRIMARY KEY,
    event_id        UUID NOT NULL REFERENCES events (id),
    endpoint_id     UUID NOT NULL REFERENCES endpoints (id),
    status          TEXT NOT NULL CHECK (status IN ('PENDING', 'DELIVERED', 'FAILED')),
    attempt_count   INTEGER NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ,
    replayed_from   UUID REFERENCES deliveries (id)
);

--changeset hookline:001-delivery-attempts
CREATE TABLE delivery_attempts (
    id           UUID PRIMARY KEY,
    delivery_id  UUID NOT NULL REFERENCES deliveries (id),
    attempted_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    http_status  INTEGER,
    latency_ms   INTEGER,
    error        TEXT
);
