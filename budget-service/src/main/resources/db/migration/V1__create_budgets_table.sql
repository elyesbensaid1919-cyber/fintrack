-- ============================================================
-- V1 — Initial schema: budgets table
-- ============================================================
-- A budget rule says: "for this category, don't spend more than
-- X amount per period (monthly, weekly, yearly)."
-- ============================================================

CREATE TYPE budget_period AS ENUM ('WEEKLY', 'MONTHLY', 'YEARLY');

CREATE TABLE budgets (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         VARCHAR(36)     NOT NULL,
    category        VARCHAR(100)    NOT NULL,       -- e.g. "Food", "Rent" — matches transaction category
    limit_amount    NUMERIC(19, 4)  NOT NULL CHECK (limit_amount > 0),
    period          budget_period   NOT NULL DEFAULT 'MONTHLY',

    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),

    -- One budget rule per user per category per period
    -- Prevents duplicates like two "Food / MONTHLY" rules for the same user
    CONSTRAINT uq_budget_user_category_period UNIQUE (user_id, category, period)
);

CREATE INDEX idx_budgets_user_id ON budgets(user_id);

-- ============================================================
-- V2 — Spending snapshots table
-- ============================================================
-- Tracks how much has been spent per user/category/period so far.
-- Kafka events update this table; queries compare it to the budget limit.
--
-- Why a separate table instead of querying transaction-service?
--   Microservices don't share databases. budget-service can't JOIN
--   against transaction-service's DB. Instead, it maintains its own
--   running total updated via Kafka events. This is the "local state"
--   pattern in event-driven architecture.
CREATE TABLE spending_snapshots (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         VARCHAR(36)     NOT NULL,
    category        VARCHAR(100)    NOT NULL,
    period          budget_period   NOT NULL,
    period_start    DATE            NOT NULL,    -- first day of the current window
    spent_amount    NUMERIC(19, 4)  NOT NULL DEFAULT 0 CHECK (spent_amount >= 0),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_snapshot_user_category_period_start
        UNIQUE (user_id, category, period, period_start)
);

CREATE INDEX idx_snapshot_lookup
    ON spending_snapshots(user_id, category, period, period_start);
