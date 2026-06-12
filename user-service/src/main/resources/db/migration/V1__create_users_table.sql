-- ============================================================
-- V1 — Initial schema: users table
-- ============================================================
-- Flyway runs this file exactly once, on first startup.
-- The filename format is mandatory:
--   V{version}__{description}.sql
--   (two underscores between version and description)
--
-- NEVER edit this file after it has run — add a V2__ file instead.
-- ============================================================

CREATE TABLE users (
    -- keycloak_id is the "sub" claim from the JWT.
    -- We use it as our primary key so we never need to do a
    -- separate "find user by keycloak ID" lookup.
    id              VARCHAR(36)  PRIMARY KEY,           -- Keycloak UUID e.g. "550e8400-e29b..."

    email           VARCHAR(255) NOT NULL UNIQUE,
    first_name      VARCHAR(100),
    last_name       VARCHAR(100),

    -- Timestamps — stored in UTC, always
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Index email for fast login lookups
CREATE INDEX idx_users_email ON users(email);
