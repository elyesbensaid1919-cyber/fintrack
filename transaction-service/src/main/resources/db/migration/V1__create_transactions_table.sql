-- ============================================================
-- V1 — Initial schema: transactions table
-- ============================================================

CREATE TYPE transaction_type AS ENUM ('INCOME', 'EXPENSE');

CREATE TABLE transactions (
    id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Who owns this transaction — taken from the JWT "sub" claim, never from request body
    user_id     VARCHAR(36)     NOT NULL,

    amount      NUMERIC(19, 4)  NOT NULL CHECK (amount > 0),
    type        transaction_type NOT NULL,           -- INCOME or EXPENSE
    category    VARCHAR(100)    NOT NULL,            -- e.g. "Food", "Salary", "Rent"
    description VARCHAR(500),                        -- optional free text
    date        DATE            NOT NULL,            -- the date the transaction occurred

    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Index by user_id — every query filters on this column first
CREATE INDEX idx_transactions_user_id      ON transactions(user_id);

-- Index by date DESC for the common "show recent transactions" query
CREATE INDEX idx_transactions_user_date    ON transactions(user_id, date DESC);

-- Index by category for budget matching queries
CREATE INDEX idx_transactions_user_category ON transactions(user_id, category);
